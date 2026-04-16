package com.banking.dao;

import com.banking.model.Account;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class AccountDao {

    private final JdbcTemplate jdbc;

    public AccountDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Account> accountMapper = (rs, rowNum) -> {
        Account a = new Account();
        a.setAccountId(rs.getInt("account_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setAccountType(rs.getString("account_type"));
        a.setBalance(rs.getBigDecimal("balance"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        // ownerName may not be present in all queries
        try { a.setOwnerName(rs.getString("full_name")); } catch (Exception ignored) {}
        return a;
    };

    // ── Create account ─────────────────────────────────────────
    public int save(Account account) {
        String sql = "INSERT INTO accounts (user_id, account_number, account_type, balance) VALUES (?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, account.getUserId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    // ── Find by userId ─────────────────────────────────────────
    public Optional<Account> findByUserId(int userId) {
        String sql = "SELECT * FROM accounts WHERE user_id = ?";
        List<Account> list = jdbc.query(sql, accountMapper, userId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // ── Find by accountId ──────────────────────────────────────
    public Optional<Account> findById(int accountId) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        List<Account> list = jdbc.query(sql, accountMapper, accountId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // ── Find by account number ─────────────────────────────────
    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = "SELECT a.*, u.full_name FROM accounts a JOIN users u ON a.user_id = u.user_id WHERE a.account_number = ?";
        List<Account> list = jdbc.query(sql, accountMapper, accountNumber);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // ── Get all accounts (admin) ───────────────────────────────
    public List<Account> findAll() {
        String sql = "SELECT a.*, u.full_name FROM accounts a JOIN users u ON a.user_id = u.user_id ORDER BY a.created_at DESC";
        return jdbc.query(sql, accountMapper);
    }

    // ── Update balance ─────────────────────────────────────────
    public void updateBalance(int accountId, BigDecimal newBalance) {
        jdbc.update("UPDATE accounts SET balance = ? WHERE account_id = ?", newBalance, accountId);
    }

    // ── Generate account number ────────────────────────────────
    public String generateAccountNumber() {
        Integer maxId = jdbc.queryForObject("SELECT COALESCE(MAX(account_id), 0) FROM accounts", Integer.class);
        return String.format("ACC%010d", (maxId == null ? 0 : maxId) + 1);
    }
}
