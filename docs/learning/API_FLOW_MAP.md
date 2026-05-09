# API Flow Map

This document explains the step-by-step flow of critical API endpoints in the savings-account-service.

## 1. Deposit Flow
`POST /api/v1/accounts/{id}/deposit`
1. **Controller**: Validates that the amount is > 0. Calls `AccountService.deposit()`.
2. **Service**:
   - Opens a `@Transactional` boundary.
   - Looks up the `Account` by ID. Throws 404 if not found.
   - Adds the deposit amount to `account.balance` using `BigDecimal.add()`.
   - Creates a new `Transaction` entity of type `DEPOSIT`.
   - Saves the updated `Account`.
   - Saves the new `Transaction`.
   - Closes `@Transactional` boundary (commits to DB).
3. **Controller**: Returns the updated Account details with HTTP 200 OK.

## 2. Withdraw Flow
`POST /api/v1/accounts/{id}/withdraw`
1. **Controller**: Validates amount > 0. Calls `AccountService.withdraw()`.
2. **Service**:
   - Opens a `@Transactional` boundary.
   - Looks up the `Account`.
   - **Business Rule Check**: Compares `account.balance` against `amount`.
   - If `amount > balance`, throws `InsufficientBalanceException`. (Transaction rolls back).
   - If valid, subtracts the amount using `BigDecimal.subtract()`.
   - Creates a new `Transaction` entity of type `WITHDRAWAL`.
   - Saves `Account` and `Transaction`.
3. **Controller**: Returns the updated Account details.

## 3. Fund Transfer Flow
`POST /api/v1/transfers`
1. **Controller**: Validates the `TransferRequest` (amount > 0, from/to IDs present). Calls `TransferService.transfer()`.
2. **Service**:
   - Opens `@Transactional` boundary.
   - Validates `fromAccountId` is not equal to `toAccountId`.
   - Looks up `senderAccount` and `receiverAccount`.
   - Checks if `senderAccount` has enough balance. Throws exception if not.
   - Deducts from `senderAccount`.
   - Adds to `receiverAccount`.
   - Creates `TRANSFER_OUT` transaction for sender.
   - Creates `TRANSFER_IN` transaction for receiver.
   - Saves both accounts and both transactions.
3. **Controller**: Returns `TransferResponse` indicating success.

## 4. Transaction History Flow
`GET /api/v1/accounts/{id}/transactions`
1. **Controller**: Receives request, optionally with date filters. Calls `TransactionService`.
2. **Service**:
   - Calls `TransactionRepository.findByAccountIdOrderByTimestampDesc()` or the between-dates variant.
3. **Repository**: Executes SQL `SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC`.
4. **Controller**: Returns list of transactions.
