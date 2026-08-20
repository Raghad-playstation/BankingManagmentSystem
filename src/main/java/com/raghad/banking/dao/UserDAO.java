package com.raghad.banking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

import com.raghad.banking.model.User;

/**
 * Data access for the users table.
 *
 * This class is responsible only for reading and writing
 * user data from/to the database.
 *
 * Password hashing and password verification are handled
 * by UserService and PasswordHasher.
 */
public class UserDAO {

    /**
     * Checks whether an email already exists.
     *
     * Used during registration to enforce FR-19
     * (no duplicate email).
     */
    public boolean existsByEmail(String email)
            throws SQLException {

        String sql =
                "SELECT 1 FROM users WHERE email = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs =
                         stmt.executeQuery()) {

                return rs.next();
            }
        }
    }

    /**
     * Finds a user by email.
     *
     * Used during login and password reset.
     */
    public Optional<User> findByEmail(String email)
            throws SQLException {

        String sql =
                "SELECT * FROM users WHERE email = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs =
                         stmt.executeQuery()) {

                if (rs.next()) {

                    return Optional.of(
                            mapRow(rs)
                    );
                }

                return Optional.empty();
            }
        }
    }

    /**
     * Finds a user by user ID.
     */
    public Optional<User> findById(Long userId)
            throws SQLException {

        String sql =
                "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs =
                         stmt.executeQuery()) {

                if (rs.next()) {

                    return Optional.of(
                            mapRow(rs)
                    );
                }

                return Optional.empty();
            }
        }
    }

    /**
     * Inserts a new user.
     *
     * The password must already be hashed by the service layer.
     * This DAO never hashes or verifies passwords.
     */
    public Long create(User user)
            throws SQLException {

        String sql =
                "INSERT INTO users "
                + "(first_name, last_name, email, "
                + "password_hash, created_at) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(
                             sql,
                             PreparedStatement.RETURN_GENERATED_KEYS
                     )) {

            stmt.setString(
                    1,
                    user.getFirstName()
            );

            stmt.setString(
                    2,
                    user.getLastName()
            );

            stmt.setString(
                    3,
                    user.getEmail()
            );

            stmt.setString(
                    4,
                    user.getPasswordHash()
            );

            stmt.setTimestamp(
                    5,
                    Timestamp.valueOf(
                            user.getCreatedAt()
                    )
            );

            stmt.executeUpdate();

            try (ResultSet keys =
                         stmt.getGeneratedKeys()) {

                if (keys.next()) {

                    return keys.getLong(1);
                }

                throw new SQLException(
                        "Creating user failed, "
                        + "no ID obtained."
                );
            }
        }
    }

    /**
     * Updates a user's password.
     *
     * The password must already be hashed by UserService.
     */
    public boolean updatePassword(
            String email,
            String newPasswordHash)
            throws SQLException {

        String sql =
                "UPDATE users "
                + "SET password_hash = ? "
                + "WHERE email = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(
                    1,
                    newPasswordHash
            );

            stmt.setString(
                    2,
                    email
            );

            int rowsUpdated =
                    stmt.executeUpdate();

            return rowsUpdated > 0;
        }
    }

    /**
     * Records a login attempt for FR-21,
     * whether it succeeded or failed.
     */
    public void recordLoginAttempt(
            String email,
            boolean successful)
            throws SQLException {

        String sql =
                "INSERT INTO login_attempts "
                + "(email, successful) "
                + "VALUES (?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(
                    1,
                    email
            );

            stmt.setBoolean(
                    2,
                    successful
            );

            stmt.executeUpdate();
        }
    }

    /**
     * Converts a database row into a User object.
     */
    private User mapRow(
            ResultSet rs)
            throws SQLException {

        User user =
                new User();

        user.setUserId(
                rs.getLong("user_id")
        );

        user.setFirstName(
                rs.getString("first_name")
        );

        user.setLastName(
                rs.getString("last_name")
        );

        user.setEmail(
                rs.getString("email")
        );

        user.setPasswordHash(
                rs.getString("password_hash")
        );

        user.setCreatedAt(
                rs.getTimestamp("created_at")
                        .toLocalDateTime()
        );

        return user;
    }
}