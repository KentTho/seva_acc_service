package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.AccountCreateRequest;
import com.banking.savings_account_service.dto.AccountResponse;
import com.banking.savings_account_service.dto.DepositRequest;
import com.banking.savings_account_service.exception.InsufficientBalanceException;
import com.banking.savings_account_service.model.Account;
import com.banking.savings_account_service.model.Transaction;
import com.banking.savings_account_service.model.User;
import com.banking.savings_account_service.repository.AccountRepository;
import com.banking.savings_account_service.repository.TransactionRepository;
import com.banking.savings_account_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account account;

    @BeforeEach
    void setUp() {
        account = Account.builder()
                .id(1L)
                .accountNumber("ACC123")
                .holderName("John Doe")
                .balance(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void deposit_success_shouldIncreaseBalanceAndCreateTransaction() {
        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setDescription("Salary deposit");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);

        AccountResponse response = accountService.deposit(1L, request);

        assertEquals(new BigDecimal("1500.00"), account.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(accountRepository, times(1)).save(account);
    }

    @Test
    void withdraw_success_shouldDecreaseBalanceAndCreateTransaction() {
        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("500.00"));
        request.setDescription("ATM withdrawal");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);

        AccountResponse response = accountService.withdraw(1L, request);

        assertEquals(new BigDecimal("500.00"), account.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(accountRepository, times(1)).save(account);
    }

    @Test
    void withdraw_insufficientBalance_shouldThrowExceptionAndNotSaveTransaction() {
        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("1500.00"));
        request.setDescription("ATM withdrawal");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(1L, request));

        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void createAccount_withInitialBalance_shouldCreateInitialDepositTransaction() {
        AccountCreateRequest request = new AccountCreateRequest();
        request.setUserId(1L);
        request.setHolderName("John Doe");
        request.setInitialBalance(new BigDecimal("500.00"));

        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponse response = accountService.createAccount(request);

        assertEquals(new BigDecimal("500.00"), response.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }
}
