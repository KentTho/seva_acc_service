package com.banking.savings_account_service.service;

import com.banking.savings_account_service.dto.TransferRequest;
import com.banking.savings_account_service.dto.TransferResponse;
import org.springframework.transaction.annotation.Transactional;

public interface TransferService {
    @Transactional
    TransferResponse transfer(TransferRequest request);
}
