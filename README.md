# Digital Banking API

## Problem Solved
This project is a Spring Boot backend prototype for core banking features. It focuses on:
- Financial correctness and safe state mutations.
- Transaction audit trails for every successful money movement.
- Consistent error handling.
- REST API design.
- Service-layer business rules.

## Features
- User management
- Account management
- Deposit
- Withdrawal
- Fund transfer
- Transaction history
- Validation
- Global exception handling
- Swagger documentation
- Unit tests

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Data JPA
- H2 Database
- Lombok
- JUnit 5
- Mockito
- SpringDoc OpenAPI

## Architecture
Client/Postman → Controller → Service → Repository → Database

## Main API Endpoints
- `POST /api/v1/users`
- `GET /api/v1/users`
- `POST /api/v1/accounts`
- `GET /api/v1/accounts/{id}`
- `POST /api/v1/accounts/{id}/deposit`
- `POST /api/v1/accounts/{id}/withdraw`
- `POST /api/v1/transfers`
- `GET /api/v1/accounts/{accountId}/transactions`

## Financial Business Rules
- Balance must never become negative.
- Deposit amount must be positive.
- Withdrawal amount must be positive.
- Transfer amount must be positive.
- Sender and receiver accounts must be different.
- Every successful money movement creates transaction records.
- Transfer is atomic with `@Transactional`.

## How To Run
- Compile the project: `.\mvnw.cmd clean compile`
- Run tests: `.\mvnw.cmd test`
- Start the application: `.\mvnw.cmd spring-boot:run`
- Access Swagger UI: `http://localhost:8080/swagger-ui/index.html` (port may vary based on configuration)

## Example API Requests

### Create User
```json
POST /api/v1/users
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "1234567890"
}
```

### Create Account
```json
POST /api/v1/accounts
{
  "userId": 1,
  "holderName": "John Doe",
  "initialBalance": 1000.00
}
```

### Deposit
```json
POST /api/v1/accounts/1/deposit
{
  "amount": 500.00,
  "description": "Salary deposit"
}
```

### Withdraw
```json
POST /api/v1/accounts/1/withdraw
{
  "amount": 200.00,
  "description": "ATM withdrawal"
}
```

### Transfer
```json
POST /api/v1/transfers
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 300.00,
  "description": "Rent payment"
}
```

### Get Transaction History
```
GET /api/v1/accounts/1/transactions
```

## AI-Assisted Development Note
This project used AI tools for discovery, review, scoped code generation, test planning, and documentation. Each change was verified with Maven build and tests.

## Planned Improvements
- JWT authentication is planned for the next iteration.
- Docker Compose.
- GitHub Actions CI.
- Kafka-based Transaction Alert Service.
- Concurrency locking with optimistic or pessimistic locking.
