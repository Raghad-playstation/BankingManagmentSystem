package com.raghad.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import com.raghad.banking.dao.AccountDAO;
import com.raghad.banking.dao.DatabaseConnection;
import com.raghad.banking.dao.TransactionDAO;
import com.raghad.banking.model.Account;
import com.raghad.banking.model.Transaction;

/**
 * Handles banking operations such as deposits.
 *
 * Business logic belongs in the service layer.
 * Database operations that belong to one banking operation
 * are executed inside a single database transaction.
 */
public class BankingService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public BankingService() {

        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Deposits money into an account.
     *
     * The balance update and transaction record are committed
     * together. If anything fails, the database transaction
     * is rolled back.
     */
    public void deposit(
            Long accountId,
            BigDecimal amount,
            String description)
            throws SQLException {

        // =========================
        // VALIDATE AMOUNT
        // =========================

        if (amount == null) {

            throw new IllegalArgumentException(
                    "Amount is required."
            );
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Deposit amount must be greater than zero."
            );
        }

        // =========================
        // DATABASE TRANSACTION
        // =========================

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try {

                connection.setAutoCommit(false);

                // =========================
                // FIND ACCOUNT
                // =========================

                Account account =
                        accountDAO
                                .findByAccountId(accountId)
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Account not found."
                                        )
                                );

                // =========================
                // CHECK ACCOUNT STATUS
                // =========================

                if (!account.isActive()) {

                    throw new IllegalArgumentException(
                            "Account is not active."
                    );
                }

                // =========================
                // CALCULATE NEW BALANCE
                // =========================

                BigDecimal currentBalance =
                        account.getBalance();

                if (currentBalance == null) {
                    currentBalance = BigDecimal.ZERO;
                }

                BigDecimal newBalance =
                        currentBalance.add(amount);

                // =========================
                // UPDATE BALANCE
                // =========================

                accountDAO.updateBalance(
                        connection,
                        accountId,
                        newBalance
                );

                // =========================
                // CREATE TRANSACTION RECORD
                // =========================

                Transaction transaction =
                        new Transaction(
                                accountId,
                                Transaction.TYPE_DEPOSIT,
                                amount,
                                description
                        );

                transactionDAO.insertTransaction(
                        connection,
                        transaction
                );

                // =========================
                // COMMIT
                // =========================

                connection.commit();

            } catch (Exception e) {

                // =========================
                // ROLLBACK
                // =========================

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new SQLException(
                        "Deposit failed.",
                        e
                );
            }
        }
    }
}