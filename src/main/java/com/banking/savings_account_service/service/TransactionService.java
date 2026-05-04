package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.TransactionResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {
    List<TransactionResponse> getTransactionsByAccount(Long accountId, LocalDateTime from, LocalDateTime to);
}
