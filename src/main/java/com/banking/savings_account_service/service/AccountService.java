package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.AccountCreateRequest;
import com.banking.savings_account_service.dto.AccountResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service interface for Account operations.
 * Defines contracts for business logic layer.
 */
public interface AccountService {

    /**
     * Create a new savings account from a DTO.
     * 
     * @param request AccountCreateRequest DTO (NOT the entity)
     * @return Created AccountResponse
     */
    @Transactional
    AccountResponse createAccount(AccountCreateRequest request);

    /**
     * Get account by ID.
     * 
     * @param id Account ID
     * @return AccountResponse
     */
    @Transactional(readOnly = true)
    AccountResponse getAccountById(Long id);

    /**
     * Get all accounts.
     * 
     * @return List of AccountResponse
     */
    @Transactional(readOnly = true)
    List<AccountResponse> getAllAccounts();

    /**
     * Update account details.
     * Note: Balance should NOT be updated here; use deposit/withdrawal endpoints
     * instead.
     * 
     * @param id         Account ID
     * @param holderName New holder name
     * @return Updated AccountResponse
     */
    @Transactional
    AccountResponse updateAccount(Long id, String holderName);

    /**
     * Delete an account.
     * 
     * @param id Account ID
     */
    @Transactional
    void deleteAccount(Long id);

    /**
     * Deposit funds into an account.
     * 
     * @param accountId Account ID
     * @param request Deposit details
     * @return Updated AccountResponse
     */
    @Transactional
    AccountResponse deposit(Long accountId, com.banking.savings_account_service.dto.DepositRequest request);

    /**
     * Withdraw funds from an account.
     * 
     * @param accountId Account ID
     * @param request Withdrawal details
     * @return Updated AccountResponse
     */
    @Transactional
    AccountResponse withdraw(Long accountId, com.banking.savings_account_service.dto.DepositRequest request);
}
