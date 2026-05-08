package com.banking.savings_account_service.controller;

import com.banking.savings_account_service.dto.AccountCreateRequest;
import com.banking.savings_account_service.dto.AccountResponse;
import com.banking.savings_account_service.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST Controller for Account operations.
 * Base URL: /api/v1/accounts
 * Handles HTTP requests for account management.
 */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Accounts", description = "Account management APIs including deposit and withdrawal")
public class AccountController {

    private final AccountService accountService;

    /**
     * POST /api/v1/accounts
     * Create a new savings account.
     * Only accepts DTO, NOT the entity directly.
     *
     * @param request AccountCreateRequest DTO (validated)
     * @return Created AccountResponse with HTTP 201
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountCreateRequest request) {
        log.info("Creating account for userId: {}", request.getUserId());

        AccountResponse created = accountService.createAccount(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * GET /api/v1/accounts/{id}
     * Retrieve account details by ID.
     *
     * @param id Account ID
     * @return AccountResponse with HTTP 200
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        log.info("Fetching account: {}", id);

        AccountResponse account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    /**
     * GET /api/v1/accounts
     * Retrieve all accounts.
     *
     * @return List of AccountResponse with HTTP 200
     */
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        log.info("Fetching all accounts");

        List<AccountResponse> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    /**
     * PUT /api/v1/accounts/{id}
     * Update account holder name.
     * Note: Balance updates are NOT allowed here; use deposit/withdrawal endpoints.
     *
     * @param id Account ID
     * @param holderName New holder name
     * @return Updated AccountResponse with HTTP 200
     */
    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long id,
            @RequestParam String holderName) {
        log.info("Updating account: {} with new holder name: {}", id, holderName);

        AccountResponse updated = accountService.updateAccount(id, holderName);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/v1/accounts/{id}
     * Delete an account.
     *
     * @param id Account ID
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        log.info("Deleting account: {}", id);

        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/v1/accounts/{id}/deposit
     * Deposit funds into an account.
     *
     * @param id Account ID
     * @param request Deposit details
     * @return Updated AccountResponse with HTTP 200
     */
    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable Long id,
            @Valid @RequestBody com.banking.savings_account_service.dto.DepositRequest request) {
        log.info("Deposit request for account: {}", id);

        AccountResponse updated = accountService.deposit(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * POST /api/v1/accounts/{id}/withdraw
     * Withdraw funds from an account.
     *
     * @param id Account ID
     * @param request Withdrawal details
     * @return Updated AccountResponse with HTTP 200
     */
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable Long id,
            @Valid @RequestBody com.banking.savings_account_service.dto.DepositRequest request) {
        log.info("Withdrawal request for account: {}", id);

        AccountResponse updated = accountService.withdraw(id, request);
        return ResponseEntity.ok(updated);
    }
}
