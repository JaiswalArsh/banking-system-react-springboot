package com.banking.dao;

import com.banking.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

@Repository
public class TransactionDao {

    private final JdbcTemplate jdbc;

    public TransactionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Transaction> txMapper = (rs, rowNum) -> {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getInt("transaction_id"));
        t.setAccountId(rs.getInt("account_id"));
        t.setTransactionType(rs.getString("transaction_type"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setDescription(rs.getString("description"));
        int ref = rs.getInt("reference_id");
        t.setReferenceId(rs.wasNull() ? null : ref);
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        try { t.setAccountNumber(rs.getString("account_number")); } catch (Exception ignored) {}
        return t;
    };

    // ── Save transaction ───────────────────────────────────────
    public int save(Transaction tx) {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, reference_id) VALUES (?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, tx.getAccountId());
            ps.setString(2, tx.getTransactionType());
            ps.setBigDecimal(3, tx.getAmount());
            ps.setBigDecimal(4, tx.getBalanceAfter());
            ps.setString(5, tx.getDescription());
            if (tx.getReferenceId() != null) ps.setInt(6, tx.getReferenceId());
            else ps.setNull(6, Types.INTEGER);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    // ── Update reference ID after transfer pair ────────────────
    public void updateReferenceId(int txId, int refId) {
        jdbc.update("UPDATE transactions SET reference_id = ? WHERE transaction_id = ?", refId, txId);
    }

    // ── Find by accountId ──────────────────────────────────────
    public List<Transaction> findByAccountId(int accountId) {
        String sql = "SELECT t.*, a.account_number FROM transactions t JOIN accounts a ON t.account_id = a.account_id WHERE t.account_id = ? ORDER BY t.created_at DESC";
        return jdbc.query(sql, txMapper, accountId);
    }

    // ── All transactions (admin) ───────────────────────────────
    public List<Transaction> findAll() {
        String sql = "SELECT t.*, a.account_number FROM transactions t JOIN accounts a ON t.account_id = a.account_id ORDER BY t.created_at DESC";
        return jdbc.query(sql, txMapper);
    }
}
