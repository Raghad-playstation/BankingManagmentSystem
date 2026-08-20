package com.raghad.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import com.raghad.banking.dao.AccountDAO;
import com.raghad.banking.dao.DatabaseConnection;
import com.raghad.banking.dao.TransactionDAO;
import com.raghad.banking.model.Account;
import com.raghad.banking.model.Transaction;

public class AccountService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AccountService() {

        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // =========================================================
    // FIND ACCOUNT BY ACCOUNT NUMBER
    // =========================================================

    public Optional<Account> findByAccountNumber(
            String accountNumber) throws SQLException {

        return accountDAO.findByAccountNumber(
                accountNumber);
    }

    // =========================================================
    // FIND ACCOUNT BY ID
    // =========================================================

    public Optional<Account> findByAccountId(
            Long accountId) throws SQLException {

        return accountDAO.findByAccountId(
                accountId);
    }

    // =========================================================
    // FIND ACCOUNTS BY USER ID
    // =========================================================

    public List<Account> findByUserId(
            Long userId) throws SQLException {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required.");
        }

        return accountDAO.findByUserId(userId);
    }

    // =========================================================
    // CREATE ACCOUNT
    // =========================================================

    public Long createAccount(
            Long userId) throws SQLException {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required.");
        }

        String accountNumber =
                generateUniqueAccountNumber();

        Account account =
                new Account(
                        userId,
                        accountNumber);

        return accountDAO.create(account);
    }

    // =========================================================
    // GET BALANCE
    // =========================================================

    public BigDecimal getBalance(
            String accountNumber) throws SQLException {

        Account account =
                accountDAO
                        .findByAccountNumber(
                                accountNumber)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Account not found."));

        return account.getBalance();
    }

    // =========================================================
    // DEPOSIT
    // =========================================================

    public void deposit(
            String accountNumber,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        Account account =
                accountDAO
                        .findByAccountNumber(
                                accountNumber)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Account not found."));

        if (!account.isActive()) {
            throw new IllegalStateException(
                    "Account is not active.");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try {

                connection.setAutoCommit(false);

                BigDecimal currentBalance =
                        accountDAO.getBalance(
                                connection,
                                accountNumber);

                if (currentBalance == null) {
                    throw new IllegalArgumentException(
                            "Account not found.");
                }

                BigDecimal newBalance =
                        currentBalance.add(amount);

                accountDAO.updateBalance(
                        connection,
                        accountNumber,
                        newBalance);

                Transaction transaction =
                        new Transaction(
                                account.getAccountId(),
                                Transaction.TYPE_DEPOSIT,
                                amount,
                                "Cash deposit");

                transactionDAO.insertTransaction(
                        connection,
                        transaction);

                connection.commit();

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw e;
            }
        }
    }

    // =========================================================
    // WITHDRAW
    // =========================================================

    public void withdraw(
            String accountNumber,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        Account account =
                accountDAO
                        .findByAccountNumber(
                                accountNumber)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Account not found."));

        if (!account.isActive()) {
            throw new IllegalStateException(
                    "Account is not active.");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try {

                connection.setAutoCommit(false);

                BigDecimal currentBalance =
                        accountDAO.getBalance(
                                connection,
                                accountNumber);

                if (currentBalance == null) {
                    throw new IllegalArgumentException(
                            "Account not found.");
                }

                if (currentBalance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient funds.");
                }

                BigDecimal newBalance =
                        currentBalance.subtract(amount);

                accountDAO.updateBalance(
                        connection,
                        accountNumber,
                        newBalance);

                Transaction transaction =
                        new Transaction(
                                account.getAccountId(),
                                Transaction.TYPE_WITHDRAWAL,
                                amount,
                                "Cash withdrawal");

                transactionDAO.insertTransaction(
                        connection,
                        transaction);

                connection.commit();

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw e;
            }
        }
    }

    // =========================================================
    // GENERATE ACCOUNT NUMBER
    // =========================================================

    private String generateUniqueAccountNumber()
            throws SQLException {

        for (int attempt = 0; attempt < 20; attempt++) {

            long number =
                    ThreadLocalRandom.current()
                            .nextLong(
                                    1_000_000_000L,
                                    10_000_000_000L);

            String accountNumber =
                    String.valueOf(number);

            if (accountDAO
                    .findByAccountNumber(
                            accountNumber)
                    .isEmpty()) {

                return accountNumber;
            }
        }

        throw new SQLException(
                "Unable to generate a unique account number.");
    }

    // =========================================================
    // VALIDATE AMOUNT
    // =========================================================

    private void validateAmount(
            BigDecimal amount) {

        if (amount == null) {

            throw new IllegalArgumentException(
                    "Amount is required.");
        }

        if (amount.compareTo(
                BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }
    }
}