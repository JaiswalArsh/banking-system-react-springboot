package com.banking.dao;

import com.banking.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbc;

    public UserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── Row Mapper ─────────────────────────────────────────────
    private final RowMapper<User> userMapper = (rs, rowNum) -> {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setEmail(rs.getString("email"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        u.setActive(rs.getBoolean("is_active"));
        return u;
    };

    // ── Find by username ───────────────────────────────────────
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        List<User> list = jdbc.query(sql, userMapper, username);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // ── Find by ID ────────────────────────────────────────────
    public Optional<User> findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        List<User> list = jdbc.query(sql, userMapper, userId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // ── Find all ──────────────────────────────────────────────
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY created_at DESC", userMapper);
    }

    // ── Insert new user ───────────────────────────────────────
    public int save(User user) {
        String sql = "INSERT INTO users (username, password, email, full_name, phone, role) VALUES (?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getRole() != null ? user.getRole() : "USER");
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    // ── Toggle active status ───────────────────────────────────
    public void toggleActive(int userId, boolean active) {
        jdbc.update("UPDATE users SET is_active = ? WHERE user_id = ?", active, userId);
    }

    // ── Check if username/email exists ─────────────────────────
    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }
}
