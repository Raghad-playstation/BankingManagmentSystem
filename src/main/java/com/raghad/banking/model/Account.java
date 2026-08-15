package com.raghad.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single bank account belonging to a User. A user may own
 * multiple accounts (see docs/class-diagram.mmd).
 *
 * deposit()/withdraw() mutate the in-memory balance and are meant to be
 * called by the service layer, which is responsible for persisting the
 * change via the DAO and enforcing atomicity (FR-20). This class does not
 * talk to the database directly — see docs/architecture.md.
 */
public class Account {

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_FROZEN = "FROZEN";
    public static final String STATUS_CLOSED = "CLOSED";

    private Long accountId;
    private Long userId;
    private String accountNumber;
    private BigDecimal balance;
    private String status;
    private LocalDateTime createdAt;

    public Account() {
    }

    public Account(Long userId, String accountNumber) {
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO;
        this.status = STATUS_ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Adds the given amount to the balance (FR-06).
     * Validation of the amount (e.g. must be positive) belongs in the
     * service layer per FR-16.
     */
    public void deposit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    /**
     * Subtracts the given amount from the balance (FR-07).
     * The service layer must check sufficient funds (FR-08) before calling
     * this — this method does not enforce that rule itself, since balance
     * checks require comparing against the stored value, which is the
     * service layer's responsibility.
     */
    public void withdraw(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

    /**
     * Convenience method matching the class diagram: withdraws from this
     * account and deposits into the target account. In practice, the
     * service layer will call withdraw/deposit separately so it can wrap
     * both calls plus the transaction records in a single atomic DB
     * transaction (FR-20) — this method is a simple in-memory equivalent,
     * useful mainly for unit testing the model in isolation.
     */
    public void transfer(Account toAccount, BigDecimal amount) {
        this.withdraw(amount);
        toAccount.deposit(amount);
    }

    public BigDecimal getBalanceSnapshot() {
        return balance;
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    @Override
    public String toString() {
        return "Account{accountNumber='" + accountNumber + "', balance=" + balance + "}";
    }
}
