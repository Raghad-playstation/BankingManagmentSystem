package com.raghad.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import com.raghad.banking.dao.AccountDAO;
import com.raghad.banking.dao.DatabaseConnection;
import com.raghad.banking.dao.TransactionDAO;
import com.raghad.banking.model.Account;
import com.raghad.banking.model.Transaction;

public class DepositWithdrawService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public DepositWithdrawService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public void deposit(
            String accountNumber,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try {
                connection.setAutoCommit(false);

                BigDecimal currentBalance =
                        accountDAO.getBalance(
                                connection,
                                accountNumber);

                if (currentBalance == null) {
                    throw new SQLException(
                            "Account not found.");
                }

                BigDecimal newBalance =
                        currentBalance.add(amount);

                Account account =
                        accountDAO.findByAccountNumber(
                                accountNumber)
                                .orElseThrow(() ->
                                        new SQLException(
                                                "Account not found."));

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

                throw new SQLException(
                        "Deposit failed.",
                        e);
            }
        }
    }

    public void withdraw(
            String accountNumber,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try {
                connection.setAutoCommit(false);

                BigDecimal currentBalance =
                        accountDAO.getBalance(
                                connection,
                                accountNumber);

                if (currentBalance == null) {
                    throw new SQLException(
                            "Account not found.");
                }

                if (currentBalance.compareTo(amount) < 0) {
                    throw new SQLException(
                            "Insufficient balance.");
                }

                BigDecimal newBalance =
                        currentBalance.subtract(amount);

                Account account =
                        accountDAO.findByAccountNumber(
                                accountNumber)
                                .orElseThrow(() ->
                                        new SQLException(
                                                "Account not found."));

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

                throw new SQLException(
                        "Withdrawal failed.",
                        e);
            }
        }
    }

    private void validateAmount(
            BigDecimal amount) throws SQLException {

        if (amount == null) {
            throw new SQLException(
                    "Please enter an amount.");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException(
                    "Amount must be greater than zero.");
        }
    }
}