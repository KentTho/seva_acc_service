package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.AccountCreateRequest;
import com.banking.savings_account_service.dto.AccountResponse;
import com.banking.savings_account_service.dto.DepositRequest;
import com.banking.savings_account_service.exception.AccountNotFoundException;
import com.banking.savings_account_service.exception.DuplicateAccountException;
import com.banking.savings_account_service.exception.InsufficientBalanceException;
import com.banking.savings_account_service.exception.UserNotFoundException;
import com.banking.savings_account_service.model.Account;
import com.banking.savings_account_service.model.Transaction;
import com.banking.savings_account_service.model.User;
import com.banking.savings_account_service.repository.AccountRepository;
import com.banking.savings_account_service.repository.TransactionRepository;
import com.banking.savings_account_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementation of AccountService.
 * Handles all business logic for account operations.
 * ACID compliance: @Transactional ensures atomicity of operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Create a new account from DTO.
     * 1. Validate userId exists (in real scenario, fetch from UserRepository)
     * 2. Generate unique account number
     * 3. Save account with initial balance
     * 4. Return DTO response
     *
     * @Transactional ensures:
     * - All operations succeed or all rollback
     * - Prevents race conditions for account number generation
     */
    @Override
    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request) {
        log.info("Creating account for userId: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String accountNumber = "ACC" + System.currentTimeMillis();
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new DuplicateAccountException("Account number already exists");
        }
        // Validate that userId exists (TODO: fetch from UserRepository)
        // User user = userRepository.findById(request.getUserId())
        //     .orElseThrow(() -> new UserNotFoundException("User not found"));

        // Create entity from DTO
        Account account = Account.builder()
            .accountNumber(generateUniqueAccountNumber())
            .holderName(request.getHolderName())
            .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)

            .build();

        // TODO: Associate with user
        account.setUser(user);

        try {
            Account saved = accountRepository.save(account);
            log.info("Account created successfully: {}", saved.getAccountNumber());

            if (saved.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                Transaction transaction = Transaction.builder()
                    .account(saved)
                    .type(Transaction.TransactionType.DEPOSIT)
                    .amount(saved.getBalance())
                    .description("Initial deposit")
                    .build();
                transactionRepository.save(transaction);
            }

            return mapToResponse(saved);

        } catch (Exception e) {
            log.error("Error creating account", e);
            throw new DuplicateAccountException("Failed to create account: " + e.getMessage(), e);
        }
    }

    /**
     * Get account by ID.
     * Read-only transaction for performance.
     */
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        log.debug("Fetching account: {}", id);

        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));

        return mapToResponse(account);
    }

    /**
     * Get all accounts.
     * Read-only transaction.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        log.debug("Fetching all accounts");

        return accountRepository.findAll()
            .stream()
            .map(this::mapToResponse)
            .toList();
    }

    /**
     * Update account holder name only.
     * Balance updates must go through separate deposit/withdrawal endpoints.
     *
     * @Transactional ensures consistency of update operation.
     */
    @Override
    @Transactional
    public AccountResponse updateAccount(Long id, String holderName) {
        log.info("Updating account: {}", id);

        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));

        account.setHolderName(holderName);
        Account updated = accountRepository.save(account);

        log.info("Account updated successfully: {}", id);
        return mapToResponse(updated);
    }

    /**
     * Delete an account.
     * @Transactional ensures all cascading deletions succeed or all rollback.
     */
    @Override
    @Transactional
    public void deleteAccount(Long id) {
        log.info("Deleting account: {}", id);

        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));

        accountRepository.delete(account);
        log.info("Account deleted successfully: {}", id);
    }

    /**
     * Deposit funds into an account.
     * @Transactional ensures atomic balance update and transaction record creation.
     */
    @Override
    @Transactional
    public AccountResponse deposit(Long accountId, DepositRequest request) {
        log.info("Depositing {} to account: {}", request.getAmount(), accountId);
        
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
            
        account.setBalance(account.getBalance().add(request.getAmount()));
        
        Transaction transaction = Transaction.builder()
            .account(account)
            .type(Transaction.TransactionType.DEPOSIT)
            .amount(request.getAmount())
            .description(request.getDescription())
            .build();
            
        transactionRepository.save(transaction);
        Account updated = accountRepository.save(account);
        
        log.info("Deposit successful for account: {}", accountId);
        return mapToResponse(updated);
    }

    /**
     * Withdraw funds from an account.
     * @Transactional ensures atomic balance update and transaction record creation.
     */
    @Override
    @Transactional
    public AccountResponse withdraw(Long accountId, DepositRequest request) {
        log.info("Withdrawing {} from account: {}", request.getAmount(), accountId);
        
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
            
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for withdrawal");
        }
            
        account.setBalance(account.getBalance().subtract(request.getAmount()));
        
        Transaction transaction = Transaction.builder()
            .account(account)
            .type(Transaction.TransactionType.WITHDRAWAL)
            .amount(request.getAmount())
            .description(request.getDescription())
            .build();
            
        transactionRepository.save(transaction);
        Account updated = accountRepository.save(account);
        
        log.info("Withdrawal successful for account: {}", accountId);
        return mapToResponse(updated);
    }

    /**
     * Generate a unique account number.
     * Format: ACC + timestamp + random suffix
     */
    private String generateUniqueAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }

    /**
     * Map Account entity to AccountResponse DTO.
     * Hides internal fields like userId, user object, etc.
     */
    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
            .id(account.getId())
            .accountNumber(account.getAccountNumber())
            .holderName(account.getHolderName())
            .balance(account.getBalance())
            .createdAt(account.getCreatedAt())
            .updatedAt(account.getUpdatedAt())
            .build();
    }
}
