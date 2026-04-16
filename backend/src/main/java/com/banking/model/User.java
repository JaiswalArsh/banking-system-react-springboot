package com.banking.model;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String phone;
    private String role;           // "USER" or "ADMIN"
    private LocalDateTime createdAt;
    private boolean isActive;

    public User() {}

    // ── Getters & Setters ──────────────────────────────────────
    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getPassword()               { return password; }
    public void setPassword(String password)  { this.password = password; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getFullName()               { return fullName; }
    public void setFullName(String fullName)  { this.fullName = fullName; }

    public String getPhone()                  { return phone; }
    public void setPhone(String phone)        { this.phone = phone; }

    public String getRole()                   { return role; }
    public void setRole(String role)          { this.role = role; }

    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)     { this.createdAt = createdAt; }

    public boolean isActive()                 { return isActive; }
    public void setActive(boolean active)     { isActive = active; }
}
