package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.AuditTrail;
import com.banking.model.Transaction;
import com.banking.util.AuditLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public Transaction create(Transaction tx, Long performedBy) throws SQLException {
        String sql = """
                INSERT INTO transactions
                    (client_id, transaction_number, type, amount, sent_from, sent_to)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tx.getClientId());
            ps.setString(2, tx.getTransactionNumber());
            ps.setString(3, tx.getType().name());
            ps.setBigDecimal(4, tx.getAmount());
            ps.setString(5, tx.getSentFrom());
            ps.setString(6, tx.getSentTo());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) tx.setId(keys.getLong(1));
        }
        AuditLogger.log("transactions", tx.getId(), AuditTrail.Action.INSERT,
                null, toJson(tx), performedBy, "CLIENT");
        return tx;
    }

    public List<Transaction> findByClientId(Long clientId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE client_id = ? ORDER BY created_at DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private Transaction map(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setClientId(rs.getLong("client_id"));
        t.setTransactionNumber(rs.getString("transaction_number"));
        t.setType(Transaction.Type.valueOf(rs.getString("type")));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setSentFrom(rs.getString("sent_from"));
        t.setSentTo(rs.getString("sent_to"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) t.setCreatedAt(ca.toLocalDateTime());
        return t;
    }

    private String toJson(Transaction t) {
        return String.format(
            "{\"transaction_number\":\"%s\",\"type\":\"%s\",\"amount\":%s,\"from\":\"%s\",\"to\":\"%s\"}",
            t.getTransactionNumber(), t.getType(), t.getAmount(), t.getSentFrom(), t.getSentTo());
    }
}
