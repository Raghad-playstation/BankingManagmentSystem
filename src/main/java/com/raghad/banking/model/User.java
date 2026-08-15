package com.raghad.banking.model;

import java.time.LocalDateTime;

/**
 * Represents a registered customer of the banking system.
 *
 * This class holds identity and credential data only. Authentication logic
 * (password hashing, session handling) belongs in the service layer, not
 * here — see the architecture notes in docs/architecture.md. The methods
 * below are declared per the class diagram but are placeholders until the
 * service layer is built; they will likely just delegate to a UserService.
 */
public class User {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(String firstName, String lastName, String email, String passwordHash) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = LocalDateTime.now();
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * TODO: implement once UserService and the DAO layer exist.
     * Real registration will validate input (FR-16), check for a duplicate
     * email (FR-19), hash the password (NFR-01), and persist via the DAO.
     */
    public void register() {
        throw new UnsupportedOperationException("Not implemented yet — see UserService");
    }

    /**
     * TODO: implement once UserService exists.
     * Real login will authenticate against the stored password hash (FR-03)
     * and start a session, logging the attempt per FR-21.
     */
    public void login() {
        throw new UnsupportedOperationException("Not implemented yet — see UserService");
    }

    /**
     * TODO: implement once UserService exists.
     * Real logout will invalidate the active session (FR-18).
     */
    public void logout() {
        throw new UnsupportedOperationException("Not implemented yet — see UserService");
    }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", email='" + email + "'}";
    }
}
