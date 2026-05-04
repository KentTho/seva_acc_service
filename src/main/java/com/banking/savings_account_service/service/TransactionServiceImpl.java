package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.TransactionResponse;
import com.banking.savings_account_service.exception.AccountNotFoundException;
import com.banking.savings_account_service.model.Transaction;
import com.banking.savings_account_service.repository.AccountRepository;
import com.banking.savings_account_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Override
    public List<TransactionResponse> getTransactionsByAccount(Long accountId, LocalDateTime from, LocalDateTime to) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException("Account not found with id: " + accountId);
        }

        List<Transaction> transactions;
        if (from != null && to != null) {
            transactions = transactionRepository.findByAccountIdAndCreatedAtBetween(accountId, from, to);
        } else {
            transactions = transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                    .limit(5)
                    .collect(Collectors.toList());
        }

        return transactions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToDto(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .type(t.getType() != null ? t.getType().name() : null)
                .amount(t.getAmount())
                .description(t.getDescription())
                .timestamp(t.getCreatedAt())
                .build();
    }
}
