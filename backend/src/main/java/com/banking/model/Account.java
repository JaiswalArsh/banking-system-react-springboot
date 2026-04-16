package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {
    private int accountId;
    private int userId;
    private String accountNumber;
    private String accountType;    // SAVINGS / CURRENT
    private BigDecimal balance;
    private LocalDateTime createdAt;

    // Optional: joined from users table
    private String ownerName;

    public Account() {}

    // ── Getters & Setters ──────────────────────────────────────
    public int getAccountId()                       { return accountId; }
    public void setAccountId(int accountId)         { this.accountId = accountId; }

    public int getUserId()                          { return userId; }
    public void setUserId(int userId)               { this.userId = userId; }

    public String getAccountNumber()                { return accountNumber; }
    public void setAccountNumber(String an)         { this.accountNumber = an; }

    public String getAccountType()                  { return accountType; }
    public void setAccountType(String at)           { this.accountType = at; }

    public BigDecimal getBalance()                  { return balance; }
    public void setBalance(BigDecimal balance)      { this.balance = balance; }

    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)     { this.createdAt = createdAt; }

    public String getOwnerName()                    { return ownerName; }
    public void setOwnerName(String ownerName)      { this.ownerName = ownerName; }
}
