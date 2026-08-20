package com.raghad.banking.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

import com.raghad.banking.dao.UserDAO;
import com.raghad.banking.exception.AuthenticationException;
import com.raghad.banking.exception.DuplicateEmailException;
import com.raghad.banking.model.User;
import com.raghad.banking.util.PasswordHasher;

/**
 * Service layer for user-related operations.
 *
 * Handles:
 * - Registration
 * - Login
 * - Password hashing
 * - Password verification
 * - Password reset
 */
public class UserService {

    private final UserDAO userDAO;

    /**
     * Normal constructor.
     */
    public UserService() {

        this.userDAO =
                new UserDAO();
    }

    /**
     * Constructor for testing.
     */
    public UserService(UserDAO userDAO) {

        this.userDAO =
                userDAO;
    }

    /**
     * Registers a new user.
     *
     * The password is hashed before it is stored.
     */
    public Long register(
            String firstName,
            String lastName,
            String email,
            String password)
            throws SQLException,
                   DuplicateEmailException {

        // =========================
        // BASIC VALIDATION
        // =========================

        if (firstName == null
                || firstName.isBlank()) {

            throw new IllegalArgumentException(
                    "First name is required."
            );
        }

        if (lastName == null
                || lastName.isBlank()) {

            throw new IllegalArgumentException(
                    "Last name is required."
            );
        }

        if (email == null
                || email.isBlank()) {

            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (password == null
                || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        // =========================
        // NORMALIZE EMAIL
        // =========================

        email =
                email.trim()
                        .toLowerCase();

        // =========================
        // CHECK DUPLICATE EMAIL
        // =========================

        if (userDAO.existsByEmail(email)) {

            throw new DuplicateEmailException(
                    "An account with this email already exists."
            );
        }

        // =========================
        // CREATE USER
        // =========================

        User user =
                new User();

        user.setFirstName(
                firstName.trim()
        );

        user.setLastName(
                lastName.trim()
        );

        user.setEmail(
                email
        );

        // IMPORTANT:
        // Never store the plain password.
        // BCrypt creates a secure password hash.

        user.setPasswordHash(
                PasswordHasher.hash(password)
        );

        user.setCreatedAt(
                LocalDateTime.now()
        );

        return userDAO.create(user);
    }

    /**
     * Logs a user in.
     *
     * The supplied password is checked against
     * the BCrypt hash stored in the database.
     */
    public User login(
            String email,
            String password)
            throws SQLException,
                   AuthenticationException {

        // =========================
        // VALIDATION
        // =========================

        if (email == null
                || email.isBlank()
                || password == null
                || password.isBlank()) {

            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        // =========================
        // NORMALIZE EMAIL
        // =========================

        email =
                email.trim()
                        .toLowerCase();

        // =========================
        // FIND USER
        // =========================

        Optional<User> userOpt =
                userDAO.findByEmail(email);

        // Do not reveal whether the email exists.

        if (userOpt.isEmpty()) {

            userDAO.recordLoginAttempt(
                    email,
                    false
            );

            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        User user =
                userOpt.get();

        // =========================
        // VERIFY PASSWORD
        // =========================

        boolean passwordCorrect =
                PasswordHasher.verify(
                        password,
                        user.getPasswordHash()
                );

        // =========================
        // RECORD LOGIN ATTEMPT
        // =========================

        userDAO.recordLoginAttempt(
                email,
                passwordCorrect
        );

        // =========================
        // CHECK RESULT
        // =========================

        if (!passwordCorrect) {

            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        return user;
    }

    /**
     * Resets a user's password.
     *
     * This version is intended for the local/student
     * banking application. It requires the user's email
     * and a new password.
     *
     * The new password is hashed using BCrypt before
     * being stored in the database.
     */
    public void resetPassword(
            String email,
            String newPassword,
            String confirmPassword)
            throws SQLException,
                   AuthenticationException {

        // =========================
        // EMAIL VALIDATION
        // =========================

        if (email == null
                || email.isBlank()) {

            throw new AuthenticationException(
                    "Email is required."
            );
        }

        // =========================
        // NEW PASSWORD VALIDATION
        // =========================

        if (newPassword == null
                || newPassword.isBlank()) {

            throw new AuthenticationException(
                    "New password is required."
            );
        }

        // =========================
        // CONFIRM PASSWORD
        // =========================

        if (confirmPassword == null
                || confirmPassword.isBlank()) {

            throw new AuthenticationException(
                    "Please confirm your new password."
            );
        }

        // =========================
        // NORMALIZE EMAIL
        // =========================

        email =
                email.trim()
                        .toLowerCase();

        // =========================
        // CHECK PASSWORD MATCH
        // =========================

        if (!newPassword.equals(
                confirmPassword)) {

            throw new AuthenticationException(
                    "Passwords do not match."
            );
        }

        // =========================
        // PASSWORD LENGTH
        // =========================

        if (newPassword.length() < 6) {

            throw new AuthenticationException(
                    "Password must be at least 6 characters."
            );
        }

        // =========================
        // FIND USER
        // =========================

        Optional<User> userOpt =
                userDAO.findByEmail(email);

        if (userOpt.isEmpty()) {

            throw new AuthenticationException(
                    "No account was found with this email."
            );
        }

        // =========================
        // HASH NEW PASSWORD
        // =========================

        String newPasswordHash =
                PasswordHasher.hash(
                        newPassword
                );

        // =========================
        // UPDATE DATABASE
        // =========================

        boolean updated =
                userDAO.updatePassword(
                        email,
                        newPasswordHash
                );

        if (!updated) {

            throw new AuthenticationException(
                    "Password reset failed."
            );
        }
    }
}
