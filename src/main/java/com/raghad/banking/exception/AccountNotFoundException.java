package com.raghad.banking.exception;

/**
 * Thrown when an account lookup fails — e.g. a transfer recipient that
 * doesn't exist (FR-09).
 */
public class AccountNotFoundException extends Exception {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
