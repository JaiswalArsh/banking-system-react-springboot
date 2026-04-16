package com.banking.controller;

import com.banking.dao.UserDao;
import com.banking.service.AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserDao userDao;
    private final AccountService accountService;

    public AdminController(UserDao userDao, AccountService accountService) {
        this.userDao = userDao;
        this.accountService = accountService;
    }

    // Helper: verify admin session
    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    // ── GET /api/admin/users ───────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        return ResponseEntity.ok(userDao.findAll());
    }

    // ── PUT /api/admin/users/{userId}/toggle ───────────────────
    @PutMapping("/users/{userId}/toggle")
    public ResponseEntity<?> toggleUser(@PathVariable int userId, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        try {
            var userOpt = userDao.findById(userId);
            if (userOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            boolean currentStatus = userOpt.get().isActive();
            userDao.toggleActive(userId, !currentStatus);
            return ResponseEntity.ok(Map.of("message", "Status updated", "isActive", !currentStatus));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── GET /api/admin/accounts ────────────────────────────────
    @GetMapping("/accounts")
    public ResponseEntity<?> getAllAccounts(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // ── GET /api/admin/transactions ────────────────────────────
    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        return ResponseEntity.ok(accountService.getAllTransactions());
    }
}
