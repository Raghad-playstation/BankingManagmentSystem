package com.raghad.banking.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.raghad.banking.model.Account;

public class AccountDAO {

    /**
     * Finds an account using its account number.
     */
    public Optional<Account> findByAccountNumber(
            String accountNumber) throws SQLException {

        String sql = """
                SELECT account_id, account_number, user_id,
                       balance, status, created_at
                FROM accounts
                WHERE account_number = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapAccount(result));
                }

                return Optional.empty();
            }
        }
    }

    /**
     * Finds an account using its account ID.
     */
    public Optional<Account> findByAccountId(
            Long accountId) throws SQLException {

        String sql = """
                SELECT account_id, account_number, user_id,
                       balance, status, created_at
                FROM accounts
                WHERE account_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapAccount(result));
                }

                return Optional.empty();
            }
        }
    }

    /**
     * Finds all accounts belonging to a specific user.
     */
    public List<Account> findByUserId(
            Long userId) throws SQLException {

        String sql = """
                SELECT account_id, account_number, user_id,
                       balance, status, created_at
                FROM accounts
                WHERE user_id = ?
                ORDER BY created_at ASC
                """;

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    accounts.add(mapAccount(result));
                }
            }
        }

        return accounts;
    }

    /**
     * Creates a new bank account.
     */
    public Long create(Account account) throws SQLException {

        String sql = """
                INSERT INTO accounts
                (user_id, account_number, balance, status, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(
                    1,
                    account.getUserId());

            statement.setString(
                    2,
                    account.getAccountNumber());

            statement.setBigDecimal(
                    3,
                    account.getBalance());

            statement.setString(
                    4,
                    account.getStatus());

            statement.setTimestamp(
                    5,
                    java.sql.Timestamp.valueOf(
                            account.getCreatedAt()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getLong(1);
                }

                throw new SQLException(
                        "Creating account failed: no ID was generated.");
            }
        }
    }

    /**
     * Gets the balance using an account number
     * within an existing database connection.
     */
    public BigDecimal getBalance(
            Connection connection,
            String accountNumber) throws SQLException {

        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_number = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBigDecimal("balance");
                }

                return null;
            }
        }
    }

    /**
     * Updates the balance using an account number
     * within an existing database transaction.
     */
    public void updateBalance(
            Connection connection,
            String accountNumber,
            BigDecimal newBalance) throws SQLException {

        String sql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setString(2, accountNumber);

            statement.executeUpdate();
        }
    }

    /**
     * Gets the balance using an account ID.
     */
    public BigDecimal getBalance(
            Long accountId) throws SQLException {

        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBigDecimal("balance");
                }

                return null;
            }
        }
    }

    /**
     * Updates the balance using an account ID
     * within an existing database transaction.
     */
    public void updateBalance(
            Connection connection,
            Long accountId,
            BigDecimal newBalance) throws SQLException {

        String sql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setLong(2, accountId);

            statement.executeUpdate();
        }
    }

    /**
     * Converts a database row into an Account object.
     */
    private Account mapAccount(
            ResultSet result) throws SQLException {

        Account account = new Account();

        account.setAccountId(
                result.getLong("account_id"));

        account.setUserId(
                result.getLong("user_id"));

        account.setAccountNumber(
                result.getString("account_number"));

        account.setBalance(
                result.getBigDecimal("balance"));

        account.setStatus(
                result.getString("status"));

        if (result.getTimestamp("created_at") != null) {

            account.setCreatedAt(
                    result.getTimestamp("created_at")
                            .toLocalDateTime());
        }

        return account;
    }
}