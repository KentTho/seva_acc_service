# Interview Study Notes

These are simple, English answers to common technical interview questions based on this project.

## 1. Tell me about your project.
"I built a Spring Boot Digital Banking API. It handles core banking operations like account creation, deposits, withdrawals, and fund transfers. I focused heavily on ensuring data integrity by using strict database transactions, immutable audit logs, and proper error handling."

## 2. What problem does this project solve?
"It solves the problem of securely tracking user balances and moving money between accounts without losing data or allowing invalid states, like negative balances."

## 3. Why is a banking backend not simple CRUD?
"In simple CRUD, you just overwrite data. In banking, you can't just overwrite a balance. You must apply a business rule (like checking for sufficient funds) and you must record an immutable audit trail (a transaction log) proving exactly why the balance changed."

## 4. Why did you use @Transactional?
"I used `@Transactional` to ensure atomicity. When transferring money, if I deduct from Account A but the database crashes before I add to Account B, the money is lost. `@Transactional` ensures both operations succeed together, or both roll back completely."

## 5. Why did you use BigDecimal?
"Standard Java types like `double` or `float` suffer from floating-point precision errors (like 0.1 + 0.2 = 0.300000004). For financial applications, every cent must be perfectly accurate, and `BigDecimal` provides exact precision."

## 6. Why do you need transaction audit records?
"To provide a verifiable history. A user's current balance should always be the sum of their historical deposits minus their withdrawals. If you only update the balance column without a log, you have no proof of what happened if there is a dispute."

## 7. What is optimistic locking? (After Phase 3)
*(To be updated after Phase 3)*

## 8. What is the difference between unit test and integration test? (After Phase 4)
*(To be updated after Phase 4)*

## 9. Why PostgreSQL and Flyway? (After Phase 1)
*(To be updated after Phase 1)*

## 10. What are the current limitations?
*(To be updated at the end of the upgrade)*
