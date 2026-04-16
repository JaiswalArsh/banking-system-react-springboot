package com.banking.controller;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Helper: get authenticated userId
    private Integer getSessionUserId(HttpSession session) {
        return (Integer) session.getAttribute("userId");
    }

    // ── GET /api/account/details ───────────────────────────────
    @GetMapping("/details")
    public ResponseEntity<?> getDetails(HttpSession session) {
        Integer userId = getSessionUserId(session);
        if (userId == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        Optional<Account> acc = accountService.getAccountByUserId(userId);
        return acc.<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(404).body(Map.of("error", "Account not found")));
    }

    // ── POST /api/account/deposit ──────────────────────────────
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer userId = getSessionUserId(session);
        if (userId == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            BigDecimal amount = new BigDecimal(body.get("amount").toString());
            String description = (String) body.getOrDefault("description", "Deposit");
            Transaction tx = accountService.deposit(userId, amount, description);
            return ResponseEntity.ok(Map.of("message", "Deposit successful", "transaction", tx));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── POST /api/account/withdraw ─────────────────────────────
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer userId = getSessionUserId(session);
        if (userId == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            BigDecimal amount = new BigDecimal(body.get("amount").toString());
            String description = (String) body.getOrDefault("description", "Withdrawal");
            Transaction tx = accountService.withdraw(userId, amount, description);
            return ResponseEntity.ok(Map.of("message", "Withdrawal successful", "transaction", tx));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── POST /api/account/transfer ─────────────────────────────
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer userId = getSessionUserId(session);
        if (userId == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            BigDecimal amount      = new BigDecimal(body.get("amount").toString());
            String toAccountNumber = body.get("toAccountNumber").toString();
            String description     = (String) body.getOrDefault("description", "Transfer");
            Transaction tx = accountService.transfer(userId, toAccountNumber, amount, description);
            return ResponseEntity.ok(Map.of("message", "Transfer successful", "transaction", tx));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── GET /api/account/transactions ─────────────────────────
    @GetMapping("/transactions")
    public ResponseEntity<?> transactions(HttpSession session) {
        Integer userId = getSessionUserId(session);
        if (userId == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        return ResponseEntity.ok(accountService.getTransactionHistory(userId));
    }
}
