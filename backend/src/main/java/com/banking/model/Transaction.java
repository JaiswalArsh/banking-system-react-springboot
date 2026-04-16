package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int accountId;
    private String transactionType;   // DEPOSIT / WITHDRAWAL / TRANSFER_IN / TRANSFER_OUT
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private Integer referenceId;
    private LocalDateTime createdAt;

    // Optional: joined from accounts/users
    private String accountNumber;

    public Transaction() {}

    // ── Getters & Setters ──────────────────────────────────────
    public int getTransactionId()                       { return transactionId; }
    public void setTransactionId(int id)                { this.transactionId = id; }

    public int getAccountId()                           { return accountId; }
    public void setAccountId(int accountId)             { this.accountId = accountId; }

    public String getTransactionType()                  { return transactionType; }
    public void setTransactionType(String tt)           { this.transactionType = tt; }

    public BigDecimal getAmount()                       { return amount; }
    public void setAmount(BigDecimal amount)            { this.amount = amount; }

    public BigDecimal getBalanceAfter()                 { return balanceAfter; }
    public void setBalanceAfter(BigDecimal ba)          { this.balanceAfter = ba; }

    public String getDescription()                      { return description; }
    public void setDescription(String description)      { this.description = description; }

    public Integer getReferenceId()                     { return referenceId; }
    public void setReferenceId(Integer referenceId)     { this.referenceId = referenceId; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }

    public String getAccountNumber()                    { return accountNumber; }
    public void setAccountNumber(String an)             { this.accountNumber = an; }
}
