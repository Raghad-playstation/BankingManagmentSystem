package com.raghad.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

import com.raghad.banking.dao.AccountDAO;
import com.raghad.banking.dao.DatabaseConnection;
import com.raghad.banking.dao.TransactionDAO;
import com.raghad.banking.exception.AccountNotFoundException;
import com.raghad.banking.exception.InsufficientFundsException;
import com.raghad.banking.model.Account;
import com.raghad.banking.model.Transaction;

public class TransferService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public TransferService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public TransferService(
            AccountDAO accountDAO,
            TransactionDAO transactionDAO) {

        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public void transfer(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount)
            throws AccountNotFoundException,
                   InsufficientFundsException,
                   SQLException {

        // Validate amount
        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be positive.");
        }

        // Prevent transferring to the same account
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account.");
        }

        // Check sender
        Optional<Account> fromAccountOpt =
                accountDAO.findByAccountNumber(fromAccountNumber);

        if (fromAccountOpt.isEmpty()) {
            throw new AccountNotFoundException(
                    "Sender account not found: "
                            + fromAccountNumber);
        }

        // Check recipient
        Optional<Account> toAccountOpt =
                accountDAO.findByAccountNumber(toAccountNumber);

        if (toAccountOpt.isEmpty()) {
            throw new AccountNotFoundException(
                    "Recipient account not found: "
                            + toAccountNumber);
        }

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();

            // Start atomic transaction
            connection.setAutoCommit(false);

            // Get current balances using the SAME connection
            BigDecimal senderBalance =
                    accountDAO.getBalance(
                            connection,
                            fromAccountNumber);

            BigDecimal recipientBalance =
                    accountDAO.getBalance(
                            connection,
                            toAccountNumber);

            if (senderBalance == null) {
                throw new AccountNotFoundException(
                        "Sender account not found.");
            }

            if (recipientBalance == null) {
                throw new AccountNotFoundException(
                        "Recipient account not found.");
            }

            // Check sufficient funds
            if (senderBalance.compareTo(amount) < 0) {
                throw new InsufficientFundsException(
                        "Insufficient funds in account "
                                + fromAccountNumber);
            }

            // Calculate new balances
            BigDecimal newSenderBalance =
                    senderBalance.subtract(amount);

            BigDecimal newRecipientBalance =
                    recipientBalance.add(amount);

            // Update sender
            accountDAO.updateBalance(
                    connection,
                    fromAccountNumber,
                    newSenderBalance);

            // Update recipient
            accountDAO.updateBalance(
                    connection,
                    toAccountNumber,
                    newRecipientBalance);

            // Record outgoing transaction
            Account sender = fromAccountOpt.get();
            Account recipient = toAccountOpt.get();

            Transaction outgoing = new Transaction(
                    sender.getAccountId(),
                    Transaction.TYPE_TRANSFER_OUT,
                    amount,
                    "Transfer to " + toAccountNumber);

            outgoing.setCounterpartyAccountId(
                    recipient.getAccountId());

            outgoing.setCreatedAt(LocalDateTime.now());

            transactionDAO.insertTransaction(
                    connection,
                    outgoing);

            // Record incoming transaction
            Transaction incoming = new Transaction(
                    recipient.getAccountId(),
                    Transaction.TYPE_TRANSFER_IN,
                    amount,
                    "Transfer from " + fromAccountNumber);

            incoming.setCounterpartyAccountId(
                    sender.getAccountId());

            incoming.setCreatedAt(LocalDateTime.now());

            transactionDAO.insertTransaction(
                    connection,
                    incoming);

            // Everything succeeded
            connection.commit();

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            throw e;

        } catch (AccountNotFoundException |
                 InsufficientFundsException |
                 IllegalArgumentException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            throw e;

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}