package com.example.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class DatabaseConstraintUpdater implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        if (args.length > 0 && "fix-constraint".equals(args[0])) {
            updateAuditLogsConstraint();
            System.exit(0); // Exit after fixing constraint
        }
    }

    public void updateAuditLogsConstraint() {
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("=== Fixing audit_logs constraint to support LOGIN_SUCCESS ===");
            
            // Check current constraint
            String checkSql = "SELECT conname, pg_get_constraintdef(c.oid) " +
                            "FROM pg_constraint c " +
                            "JOIN pg_class t ON c.conrelid = t.oid " +
                            "WHERE t.relname = 'audit_logs' AND conname = 'audit_logs_action_check'";
            
            try (PreparedStatement stmt = connection.prepareStatement(checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Current constraint found: " + rs.getString(2));
                } else {
                    System.out.println("No existing constraint found");
                }
            }

            // Drop existing constraint
            System.out.println("Dropping existing constraint...");
            String dropSql = "ALTER TABLE audit_logs DROP CONSTRAINT IF EXISTS audit_logs_action_check";
            try (PreparedStatement stmt = connection.prepareStatement(dropSql)) {
                stmt.executeUpdate();
                System.out.println("✓ Constraint dropped successfully");
            }

            // Create new constraint with all enum values including LOGIN_SUCCESS
            System.out.println("Creating updated constraint...");
            String createSql = "ALTER TABLE audit_logs ADD CONSTRAINT audit_logs_action_check " +
                             "CHECK (action IN ('CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGIN_SUCCESS', " +
                             "'LOGOUT', 'LOGIN_FAILED', 'PASSWORD_CHANGE', 'ROLE_CHANGE', " +
                             "'ACCOUNT_ENABLED', 'ACCOUNT_DISABLED', 'VIEW', 'EXPORT', 'IMPORT'))";
            
            try (PreparedStatement stmt = connection.prepareStatement(createSql)) {
                stmt.executeUpdate();
                System.out.println("✓ New constraint created successfully!");
            }

            // Verify the new constraint
            try (PreparedStatement stmt = connection.prepareStatement(checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Updated constraint: " + rs.getString(2));
                }
            }

            System.out.println("\n=== SUCCESS: OAuth2 login should now work without constraint errors! ===");
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating constraint: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
