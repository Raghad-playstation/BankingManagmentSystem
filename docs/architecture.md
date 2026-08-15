# Architecture

## Overview

The system is built as four layers, each depending only on the layer directly beneath it:

```
JavaFX UI layer
      |
Service layer
      |
DAO layer
      |
SQL database
```

## Layers

### JavaFX UI layer

Screens: login, registration, dashboard, deposit, withdraw, transfer, transaction history, expenses.

The UI layer's only job is to collect input, call the service layer, and display results. It contains no business rules — it never decides whether a transfer is valid, and it never talks to the database directly.

### Service layer

Contains the business logic: checking sufficient balance, verifying a recipient account exists, coordinating the steps of a transfer, enforcing that balance updates and transaction records commit atomically (see `FR-20` in `requirements.md`).

This is the layer that would need updated tests if a business rule changed (e.g. adding a minimum balance requirement in V2). The UI and DAO layers should not need to change for that kind of update.

### DAO layer (Data Access Object)

Handles all JDBC calls: `SELECT`, `INSERT`, `UPDATE`. Contains no business logic — it doesn't know what a "sufficient balance" is, it only knows how to fetch and update rows. This separation means the database technology (or even switching from SQL to something else later) could change without touching the service layer's business rules.

### SQL database

Persistent storage, structured as described in the ERD: `users`, `accounts`, `transactions`, `expenses`.

## Why this separation matters

1. **Testability.** Business logic in the service layer can be unit tested without a real database or a running UI, by substituting a fake DAO.
2. **Single responsibility.** Each layer has one reason to change — a UI redesign doesn't touch business rules, and a business rule change doesn't touch SQL queries.
3. **Matches the requirements.** This structure directly implements `NFR-08` (OOP separation between UI, business logic, and data access) and `NFR-09` (data access only through a dedicated layer) from `requirements.md`.

## Data flow example: a transfer

1. Customer enters transfer details in the UI.
2. UI calls `TransferService.transfer(fromAccount, toAccount, amount)`.
3. Service layer verifies the recipient exists and the sender has sufficient funds (via DAO calls).
4. If valid, the service layer begins a SQL transaction, updates both balances, inserts two transaction records, and commits.
5. Service layer returns the result to the UI, which updates the displayed balance.

See `sequence-diagram-transfer.mmd` for the full step-by-step version of this flow.
