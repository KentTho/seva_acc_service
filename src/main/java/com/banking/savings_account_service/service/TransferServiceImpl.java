package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.TransferRequest;
import com.banking.savings_account_service.dto.TransferResponse;
import com.banking.savings_account_service.exception.AccountNotFoundException;
import com.banking.savings_account_service.exception.InsufficientBalanceException;
import com.banking.savings_account_service.model.Account;
import com.banking.savings_account_service.model.Transaction;
import com.banking.savings_account_service.repository.AccountRepository;
import com.banking.savings_account_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferServiceImpl implements TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        log.info("Processing transfer from account {} to account {}", request.getFromAccountId(), request.getToAccountId());

        if (request.getFromAccountId().equals(request.getToAccountId())) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different");
        }

        Account sender = accountRepository.findById(request.getFromAccountId())
                .orElseThrow(() -> new AccountNotFoundException("Sender account not found with id: " + request.getFromAccountId()));

        Account receiver = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new AccountNotFoundException("Receiver account not found with id: " + request.getToAccountId()));

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for transfer");
        }

        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        Transaction senderTransaction = Transaction.builder()
                .account(sender)
                .type(Transaction.TransactionType.TRANSFER_OUT)
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "Transfer to " + request.getToAccountId())
                .build();

        Transaction receiverTransaction = Transaction.builder()
                .account(receiver)
                .type(Transaction.TransactionType.TRANSFER_IN)
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "Transfer from " + request.getFromAccountId())
                .build();

        accountRepository.save(sender);
        accountRepository.save(receiver);
        transactionRepository.save(senderTransaction);
        transactionRepository.save(receiverTransaction);

        log.info("Transfer successful from {} to {}", request.getFromAccountId(), request.getToAccountId());

        return TransferResponse.builder()
                .fromAccountId(sender.getId())
                .toAccountId(receiver.getId())
                .amount(request.getAmount())
                .status("SUCCESS")
                .message("Transfer completed successfully")
                .build();
    }
}
