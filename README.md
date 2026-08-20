# Banking Management System

This is a Java-based banking management system developed as a Computer Science project. The project demonstrates object-oriented programming, JavaFX GUI development, MySQL database integration, JDBC, and basic software engineering practices.

The system allows users to create an account, log in, manage their bank accounts, and perform basic banking transactions such as deposits, withdrawals, and transfers. The changes are stored in a MySQL database, so the system works with persistent data instead of only displaying temporary values.

The project was developed using requirements, database design, UML diagrams, and a layered architecture. The related documentation and diagrams can be found in the `/docs` folder.

## Technologies

- Java
- JavaFX
- Maven
- MySQL
- JDBC
- Git & GitHub
- Visual Studio Code

## Main Features

- User registration and login
- Email validation and duplicate email checking
- Account creation
- Unique account number generation
- Deposit
- Withdrawal
- Transfer between accounts
- Transaction records
- Balance updates
- Logout
- Basic input validation and error handling

## Project Structure

The project is organized into several layers:

- `model` - contains the main data classes such as User, Account, and Transaction
- `dao` - handles communication with the MySQL database
- `service` - contains the main business logic
- `ui` - contains the JavaFX screens
- `exception` - contains custom exceptions
- `resources/db` - contains the database schema

The main application flow is Login → Dashboard. From the dashboard, the user can access the banking functions and log out to return to the login screen.

## Database

The project uses MySQL and creates a database called `banking_system`.

The database includes tables for:

- Users
- Accounts
- Transactions
- Expenses
- Login attempts

The database schema is available in `src/main/resources/db/schema.sql`.

## Transactions

The banking operations use database transactions so that related changes are handled together.

For example, during a transfer, the sender's balance is decreased, the recipient's balance is increased, and the transaction is recorded. If something goes wrong, the changes are rolled back instead of leaving the database in an incomplete state.

The system also checks for cases such as insufficient funds, invalid amounts, missing accounts, and transfers to the same account.

## Database Configuration

The Java application connects to MySQL using the `DB_PASSWORD` environment variable instead of storing the database password directly in the source code.

Before running the application, set the variable in PowerShell:

$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"

The actual password should not be committed to GitHub.

## Running the Project

Make sure Java, Maven, and MySQL are installed and that MySQL is running.

Create the database using:

Get-Content .\src\main\resources\db\schema.sql | mysql -u root -p

Then set the database password:

$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"

Compile the project:

mvn clean compile

Run the application:

mvn javafx:run

## Challenges During Development

The project required debugging and configuration before everything worked correctly.

Some of the main difficulties were setting up Maven and JavaFX, organizing the Maven package structure correctly, connecting Java to MySQL, and fixing compilation errors when the UI classes were changed.

One issue occurred when the LoginView constructor was changed but MainApp was still using the old constructor. This caused Maven compilation errors until the application navigation was updated.

Another issue was the database password configuration. MySQL itself was working, but the Java application was looking for a DB_PASSWORD environment variable. Once this was configured correctly, the application was able to connect to the database and login worked normally.

The project also required debugging the database transactions to make sure that balance updates and transaction records were handled together.

## Testing

The system was tested by compiling and running the application and checking the database during development.

The final version was successfully compiled with Maven and the JavaFX application was able to connect to the MySQL database and authenticate users.

The main functionality tested includes:

- Registration
- Login
- Dashboard navigation
- Account creation
- Deposits
- Withdrawals
- Transfers
- Balance updates
- Transaction records
- Logout

## Documentation

The `/docs` folder contains the project requirements and design documentation, including UML and architecture diagrams.

## Project Status

**Version 1.0 - Completed**

The main requirements and banking functionality have been implemented and tested.

## Author

Raghad Almubark