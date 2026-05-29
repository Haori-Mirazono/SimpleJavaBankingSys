package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.AuditTrail;
import com.banking.model.Client;
import com.banking.util.AuditLogger;

import java.sql.*;
import java.util.Optional;

public class ClientDAO {

    public Client create(Client client, Long performedBy) throws SQLException {
        String sql = """
                INSERT INTO clients
                    (user_id, first_name, middle_name, last_name, suffix, gender, date_of_birth)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, client.getUserId());
            ps.setString(2, client.getFirstName());
            ps.setString(3, client.getMiddleName());
            ps.setString(4, client.getLastName());
            ps.setString(5, client.getSuffix());
            ps.setString(6, client.getGender());
            ps.setDate(7, Date.valueOf(client.getDateOfBirth()));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) client.setId(keys.getLong(1));
        }
        AuditLogger.log("clients", client.getId(), AuditTrail.Action.INSERT,
                null, toJson(client), performedBy, "CLIENT");
        return client;
    }

    public Optional<Client> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM clients WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    public Optional<Client> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        }
        return Optional.empty();
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setUserId(rs.getLong("user_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setMiddleName(rs.getString("middle_name"));
        c.setLastName(rs.getString("last_name"));
        c.setSuffix(rs.getString("suffix"));
        c.setGender(rs.getString("gender"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) c.setDateOfBirth(dob.toLocalDate());
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) c.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) c.setUpdatedAt(ua.toLocalDateTime());
        return c;
    }

    private String toJson(Client c) {
        return String.format(
            "{\"first_name\":\"%s\",\"last_name\":\"%s\",\"gender\":\"%s\"}",
            c.getFirstName(), c.getLastName(), c.getGender());
    }
}
