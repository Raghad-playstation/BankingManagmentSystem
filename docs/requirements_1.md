# Banking Management System — Requirements (V1)

## 1. User Requirements

These describe what the customer wants to do.

| ID | Requirement |
|----|-------------|
| UR-01 | Register a new account |
| UR-02 | Log in |
| UR-03 | View my account |
| UR-04 | Deposit money |
| UR-05 | Withdraw money |
| UR-06 | Transfer money to another account |
| UR-07 | Receive money from another user |
| UR-08 | View transaction history |
| UR-09 | Search/filter transactions |
| UR-10 | Record an expense |
| UR-11 | Log out |

## 2. Functional Requirements (System Requirements)

| ID | Requirement |
|----|-------------|
| FR-01 | The system shall allow a new customer to register |
| FR-02 | The system shall create a unique bank account for each registered customer |
| FR-03 | The system shall authenticate customers before granting access |
| FR-04 | The system shall prevent users from accessing another customer's information |
| FR-05 | The system shall display the customer's current balance |
| FR-06 | The system shall process deposits |
| FR-07 | The system shall process withdrawals |
| FR-08 | The system shall prevent withdrawals/transfers when funds are insufficient |
| FR-09 | The system shall verify that a recipient account exists before transferring |
| FR-10 | The system shall transfer money between accounts |
| FR-11 | The system shall record transfers as transactions for both the sender and the recipient |
| FR-12 | The system shall store and display transaction history per account |
| FR-13 | The system shall allow searching/filtering of transactions (e.g. by date, type, amount) |
| FR-14 | The system shall allow customers to record expenses |
| FR-15 | The system shall persist all application data in a SQL database |
| FR-16 | The system shall validate all user input before processing |
| FR-17 | The system shall handle errors appropriately and communicate them clearly to the user |
| FR-18 | The system shall allow a customer to log out and invalidate the active session |
| FR-19 | The system shall prevent duplicate registration using the same email/username |
| FR-20 | The system shall ensure that a transfer's balance updates and transaction records commit as a single atomic operation (all-or-nothing), so a failure cannot leave money debited from one account without crediting the other |
| FR-21 | The system shall log every login attempt (successful or failed) with a timestamp |
| FR-22 | The system shall log every completed transaction with a timestamp, for auditing purposes |

## 3. Non-Functional Requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR-01 | Security | Passwords shall be hashed (e.g. BCrypt) and never stored or transmitted in plaintext |
| NFR-02 | Security | All SQL queries shall use parameterized statements (PreparedStatement) to prevent SQL injection |
| NFR-03 | Security | A customer's session shall expire after a period of inactivity |
| NFR-04 | Usability | The interface shall provide clear feedback for every action (success, failure, validation error) |
| NFR-05 | Reliability | The system shall not lose or corrupt data if the application closes unexpectedly mid-transaction |
| NFR-06 | Data integrity | Account balances shall always equal the net effect of that account's recorded transactions |
| NFR-07 | Data integrity | Money transfers shall be atomic — see FR-20 |
| NFR-08 | Maintainability | The codebase shall follow OOP principles with clear separation between UI, business logic, and data access layers |
| NFR-09 | Maintainability | Database access shall go through a dedicated data-access layer, not be called directly from the UI |

## 4. Explicitly Out of Scope (V1)

- AI features / AI financial advisor
- Loans
- Credit cards
- Multiple currencies
- Real bank APIs or real payments
- Admin dashboard
- Complex financial products

These may become V2 features, but only after V1 is fully complete.

## 5. Change Log from Original Draft

- Added FR-18 (logout/session invalidation) and FR-19 (duplicate registration prevention) — gaps in the original functional list
- Added FR-20 (atomic transfer commit) — critical for data integrity in a multi-user banking system, ties directly to the transfer use case's `<<include>>` steps
- Added FR-21 / FR-22 (login and transaction audit logging) — lightweight but demonstrates real-system thinking without the scope of a full admin dashboard
- Split "Security / Usability / Reliability / Data integrity / Maintainability" from a category list into concrete, testable NFRs (NFR-01 to NFR-09)
