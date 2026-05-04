package com.banking.savings_account_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class UserCreateRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank
    @Email
    private String email;
}
