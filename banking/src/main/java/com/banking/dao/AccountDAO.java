package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.dao.base.BaseDAO;
import com.banking.model.Account;
import com.banking.model.AuditTrail;
import com.banking.security.InputSanitizer;
import com.banking.util.AuditLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * OOP — Implements BaseDAO<Account, Long>.
 * All queries use PreparedStatements — no string concatenation with user input.
 */
public class AccountDAO implements BaseDAO<Account, Long> {

    @Override
    public Account create(Account account, Long performedBy) throws SQLException {
        String sql = "INSERT INTO accounts (client_id, number, name, balance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, account.getClientId());
            ps.setString(2, account.getNumber());
            ps.setString(3, account.getName());
            ps.setBigDecimal(4, account.getBalance());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) account.setId(keys.getLong(1));
        }
        AuditLogger.log("accounts", account.getId(), AuditTrail.Action.INSERT,
                null, account.toAuditJson(), performedBy, "CLIENT");
        return account;
    }

    @Override
    public Optional<Account> findById(Long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM accounts WHERE id = ?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Account> findAll() throws SQLException {
        List<Account> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM accounts");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public void update(Account account, Long performedBy) throws SQLException {
        updateBalance(account, performedBy);
    }

    @Override
    public void delete(Long id, Long performedBy) throws SQLException {
        String old = findById(id).map(Account::toAuditJson).orElse("{}");
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
        AuditLogger.log("accounts", id, AuditTrail.Action.DELETE, old, null, performedBy, "ADMIN");
    }

    // ── Custom methods ────────────────────────────────────────────────────────

    public List<Account> findByClientId(Long clientId) throws SQLException {
        List<Account> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM accounts WHERE client_id = ?")) {
            ps.setLong(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<Account> findByNumber(String number) throws SQLException {
        String safe = InputSanitizer.sanitizeAccountNumber(number);
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM accounts WHERE number = ?")) {
            ps.setString(1, safe);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    public void updateBalance(Account account, Long performedBy) throws SQLException {
        String old = findById(account.getId()).map(Account::toAuditJson).orElse("{}");
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE accounts SET balance = ? WHERE id = ?")) {
            ps.setBigDecimal(1, account.getBalance());
            ps.setLong(2, account.getId());
            ps.executeUpdate();
        }
        AuditLogger.log("accounts", account.getId(), AuditTrail.Action.UPDATE,
                old, account.toAuditJson(), performedBy, "CLIENT");
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private Account map(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setId(rs.getLong("id"));
        a.setClientId(rs.getLong("client_id"));
        a.setNumber(rs.getString("number"));
        a.setName(rs.getString("name"));
        a.setBalance(rs.getBigDecimal("balance"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) a.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) a.setUpdatedAt(ua.toLocalDateTime());
        return a;
    }
}
