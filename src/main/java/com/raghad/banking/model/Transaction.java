package com.raghad.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single recorded transaction: a deposit, withdrawal, or one
 * side of a transfer. See docs/erd (transactions table) for the schema
 * this maps to, and docs/sequence-diagram-transfer.mmd for how two of
 * these get created for a single transfer.
 *
 * This is intentionally a plain data record with no business behavior —
 * creating and validating transactions is the service layer's job.
 */
public class Transaction {

    public static final String TYPE_DEPOSIT = "DEPOSIT";
    public static final String TYPE_WITHDRAWAL = "WITHDRAWAL";
    public static final String TYPE_TRANSFER_OUT = "TRANSFER_OUT";
    public static final String TYPE_TRANSFER_IN = "TRANSFER_IN";

    private Long transactionId;
    private Long accountId;
    private Long counterpartyAccountId;
    private String type;
    private BigDecimal amount;
    private String description;
    private LocalDateTime createdAt;

    public Transaction() {
    }

    public Transaction(Long accountId, String type, BigDecimal amount, String description) {
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getCounterpartyAccountId() {
        return counterpartyAccountId;
    }

    public void setCounterpartyAccountId(Long counterpartyAccountId) {
        this.counterpartyAccountId = counterpartyAccountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Transaction{type='" + type + "', amount=" + amount + ", createdAt=" + createdAt + "}";
    }
}
