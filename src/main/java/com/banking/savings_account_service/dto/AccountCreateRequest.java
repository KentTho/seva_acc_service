package com.banking.savings_account_service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating a new savings account.
 * Client should NOT be able to set balance directly - this is done by the service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreateRequest {

    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotBlank(message = "Account holder name cannot be empty")
    @Size(min = 2, max = 100, message = "Holder name must be between 2-100 characters")
    private String holderName;

    /**
     * Optional initial balance for the account.
     * If not provided, account is created with zero balance.
     * Must be non-negative.
     */
    @DecimalMin(value = "0.0", message = "Initial balance cannot be negative")
    private BigDecimal initialBalance;
}
