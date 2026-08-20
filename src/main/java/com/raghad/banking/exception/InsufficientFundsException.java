package com.raghad.banking.exception;

/**
 * Thrown when a withdrawal or transfer is attempted with insufficient
 * balance (FR-08).
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
