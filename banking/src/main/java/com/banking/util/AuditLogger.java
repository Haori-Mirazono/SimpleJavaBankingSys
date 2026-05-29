package com.banking.util;

import com.banking.config.DatabaseConfig;
import com.banking.model.AuditTrail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Centralised audit logger.
 * Call AuditLogger.log(...) from any DAO after an INSERT / UPDATE / DELETE.
 */
public class AuditLogger {

    private AuditLogger() {}

    public static void log(String tableName, Long recordId, AuditTrail.Action action,
                           String oldValue, String newValue,
                           Long performedBy, String performedByRole) {
        String sql = """
                INSERT INTO audit_trail
                    (table_name, record_id, action, old_value, new_value, performed_by, performed_by_role)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tableName);
            ps.setLong(2, recordId);
            ps.setString(3, action.name());
            ps.setString(4, oldValue);
            ps.setString(5, newValue);
            if (performedBy != null) ps.setLong(6, performedBy);
            else ps.setNull(6, java.sql.Types.BIGINT);
            ps.setString(7, performedByRole);

            ps.executeUpdate();
        } catch (SQLException e) {
            // Audit failures should never crash the main flow — log to stderr
            System.err.println("[AUDIT ERROR] " + e.getMessage());
        }
    }
}
