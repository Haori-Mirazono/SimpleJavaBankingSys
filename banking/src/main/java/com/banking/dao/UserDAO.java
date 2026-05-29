package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.dao.base.BaseDAO;
import com.banking.exception.AccountLockedException;
import com.banking.model.AuditTrail;
import com.banking.model.User;
import com.banking.security.InputSanitizer;
import com.banking.util.AuditLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * OOP — Implements BaseDAO<User, Long>.
 * All queries use PreparedStatements (SQL injection protection).
 * Input is sanitized before reaching here via InputSanitizer.
 */
public class UserDAO implements BaseDAO<User, Long> {

    private static final int MAX_ATTEMPTS = 3;

    // ── BaseDAO contract ──────────────────────────────────────────────────────

    @Override
    public User create(User user, Long performedBy) throws SQLException {
        String sql = "INSERT INTO users (username, password, failed_attempts, is_locked) VALUES (?, ?, 0, FALSE)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) user.setId(keys.getLong(1));
        }
        AuditLogger.log("users", user.getId(), AuditTrail.Action.INSERT,
                null, user.toAuditJson(), performedBy, "CLIENT");
        return user;
    }

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public void update(User user, Long performedBy) throws SQLException {
        String old = findById(user.getId()).map(User::toAuditJson).orElse("{}");
        String sql = "UPDATE users SET username = ?, is_locked = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setBoolean(2, user.isLocked());
            ps.setLong(3, user.getId());
            ps.executeUpdate();
        }
        AuditLogger.log("users", user.getId(), AuditTrail.Action.UPDATE,
                old, user.toAuditJson(), performedBy, "CLIENT");
    }

    @Override
    public void delete(Long id, Long performedBy) throws SQLException {
        String old = findById(id).map(User::toAuditJson).orElse("{}");
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
        AuditLogger.log("users", id, AuditTrail.Action.DELETE, old, null, performedBy, "ADMIN");
    }

    // ── Custom finders ────────────────────────────────────────────────────────

    public Optional<User> findByUsername(String username) throws SQLException {
        // Sanitize before using in query (PreparedStatement is still the real defence)
        String safe = InputSanitizer.sanitizeUsername(username);
        String sql  = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, safe);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    // ── Login attempt tracking ────────────────────────────────────────────────

    /**
     * Increments failed_attempts. Locks after MAX_ATTEMPTS.
     * @return remaining attempts (0 = just locked)
     */
    public int recordFailedAttempt(Long userId) throws SQLException {
        User before  = findById(userId).orElseThrow();
        int attempts = before.getFailedAttempts() + 1;
        boolean lock = attempts >= MAX_ATTEMPTS;

        String sql = "UPDATE users SET failed_attempts = ?, is_locked = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attempts);
            ps.setBoolean(2, lock);
            ps.setLong(3, userId);
            ps.executeUpdate();
        }
        AuditLogger.log("users", userId, AuditTrail.Action.UPDATE,
                "{\"failed_attempts\":" + before.getFailedAttempts() + "}",
                "{\"failed_attempts\":" + attempts + ",\"is_locked\":" + lock + "}",
                userId, "SYSTEM");
        return MAX_ATTEMPTS - attempts;
    }

    public void resetFailedAttempts(Long userId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE users SET failed_attempts = 0 WHERE id = ?")) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFailedAttempts(rs.getInt("failed_attempts"));
        u.setLocked(rs.getBoolean("is_locked"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) u.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) u.setUpdatedAt(ua.toLocalDateTime());
        return u;
    }
}
