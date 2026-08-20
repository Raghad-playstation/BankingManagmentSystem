package com.raghad.banking.dao;

import com.raghad.banking.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for the transactions table.
 *
 * insertTransaction() takes a Connection parameter for the same reason
 * AccountDAO.updateBalance() does: the service layer needs to run a
 * balance update and two transaction inserts as one atomic unit (FR-20).
 * See docs/sequence-diagram-transfer.mmd.
 */
public class TransactionDAO {

    /**
     * Inserts a transaction record as part of an existing (possibly
     * multi-statement) database transaction. Returns the generated ID.
     */
    public Long insertTransaction(Connection conn, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(account_id, counterparty_account_id, type, amount, description, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, transaction.getAccountId());

            if (transaction.getCounterpartyAccountId() != null) {
                stmt.setLong(2, transaction.getCounterpartyAccountId());
            } else {
                stmt.setNull(2, java.sql.Types.BIGINT);
            }

            stmt.setString(3, transaction.getType());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setString(5, transaction.getDescription());
            stmt.setTimestamp(6, Timestamp.valueOf(transaction.getCreatedAt()));

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Creating transaction failed, no ID obtained.");
            }
        }
    }

    /**
     * Returns an account's full transaction history, most recent first
     * (FR-12). Uses its own connection since this is a plain read.
     */
    public List<Transaction> findByAccountId(Long accountId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                return mapRows(rs);
            }
        }
    }

    /**
     * Searches/filters an account's transactions by type and/or date range
     * (FR-13). Pass null for any filter you don't want applied.
     */
    public List<Transaction> search(Long accountId, String type, Timestamp from, Timestamp to) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM transactions WHERE account_id = ?");

        if (type != null) {
            sql.append(" AND type = ?");
        }
        if (from != null) {
            sql.append(" AND created_at >= ?");
        }
        if (to != null) {
            sql.append(" AND created_at <= ?");
        }
        sql.append(" ORDER BY created_at DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            stmt.setLong(paramIndex++, accountId);
            if (type != null) {
                stmt.setString(paramIndex++, type);
            }
            if (from != null) {
                stmt.setTimestamp(paramIndex++, from);
            }
            if (to != null) {
                stmt.setTimestamp(paramIndex, to);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                return mapRows(rs);
            }
        }
    }

    private List<Transaction> mapRows(ResultSet rs) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        while (rs.next()) {
            Transaction t = new Transaction();
            t.setTransactionId(rs.getLong("transaction_id"));
            t.setAccountId(rs.getLong("account_id"));

            long counterparty = rs.getLong("counterparty_account_id");
            t.setCounterpartyAccountId(rs.wasNull() ? null : counterparty);

            t.setType(rs.getString("type"));
            t.setAmount(rs.getBigDecimal("amount"));
            t.setDescription(rs.getString("description"));
            t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            transactions.add(t);
        }
        return transactions;
    }
}
