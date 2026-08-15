package com.raghad.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a customer-recorded expense (FR-14), separate from the
 * transaction ledger. See docs/erd for the schema and docs/architecture.md
 * for the note on why Expense is kept separate from Transaction in V1.
 */
public class Expense {

    private Long expenseId;
    private Long accountId;
    private String category;
    private BigDecimal amount;
    private String description;
    private LocalDate expenseDate;

    public Expense() {
    }

    public Expense(Long accountId, String category, BigDecimal amount, String description, LocalDate expenseDate) {
        this.accountId = accountId;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.expenseDate = expenseDate;
    }

    public Long getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(Long expenseId) {
        this.expenseId = expenseId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    @Override
    public String toString() {
        return "Expense{category='" + category + "', amount=" + amount + ", date=" + expenseDate + "}";
    }
}
