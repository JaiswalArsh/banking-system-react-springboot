package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.UserDao;
import com.banking.model.Account;
import com.banking.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AuthService {

    private final UserDao userDao;
    private final AccountDao accountDao;

    public AuthService(UserDao userDao, AccountDao accountDao) {
        this.userDao = userDao;
        this.accountDao = accountDao;
    }

    // ── Register new user + auto-create account ────────────────
    public User register(User user) {
        if (userDao.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userDao.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        user.setRole("USER");
        int userId = userDao.save(user);
        user.setUserId(userId);

        // Auto-create savings account
        Account account = new Account();
        account.setUserId(userId);
        account.setAccountNumber(accountDao.generateAccountNumber());
        account.setAccountType("SAVINGS");
        account.setBalance(BigDecimal.ZERO);
        accountDao.save(account);

        return user;
    }

    // ── Login ──────────────────────────────────────────────────
    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userDao.findByUsername(username);
        if (userOpt.isEmpty()) return Optional.empty();

        User user = userOpt.get();
        if (!user.isActive()) throw new RuntimeException("Account is disabled");

        // Plain text comparison (production: use BCrypt)
        if (!user.getPassword().equals(password)) return Optional.empty();

        // Clear password before returning
        user.setPassword(null);
        return Optional.of(user);
    }

    public Optional<User> findById(int userId) {
        Optional<User> userOpt = userDao.findById(userId);
        userOpt.ifPresent(u -> u.setPassword(null));
        return userOpt;
    }
}
