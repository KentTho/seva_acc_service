package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.UserCreateRequest;
import com.banking.savings_account_service.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreateRequest request);
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserCreateRequest request);
    void deleteUser(Long id);
}
