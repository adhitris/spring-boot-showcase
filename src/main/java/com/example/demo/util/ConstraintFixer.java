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
public class ConstraintFixer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        if (args.length > 0 && "fix-constraint".equals(args[0])) {
            fixAuditLogsConstraint();
        }
    }

    public void fixAuditLogsConstraint() {
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("Checking current constraint...");
            
            // Check current constraint
            String checkSql = "SELECT conname, pg_get_constraintdef(c.oid) " +
                            "FROM pg_constraint c " +
                            "JOIN pg_class t ON c.conrelid = t.oid " +
                            "WHERE t.relname = 'audit_logs' AND conname = 'audit_logs_action_check'";
            
            try (PreparedStatement stmt = connection.prepareStatement(checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Current constraint: " + rs.getString(2));
                } else {
                    System.out.println("No constraint found");
                }
            }

            // Drop existing constraint
            System.out.println("Dropping existing constraint...");
            String dropSql = "ALTER TABLE audit_logs DROP CONSTRAINT IF EXISTS audit_logs_action_check";
            try (PreparedStatement stmt = connection.prepareStatement(dropSql)) {
                stmt.executeUpdate();
                System.out.println("Constraint dropped successfully");
            }

            // Create new constraint with all enum values
            System.out.println("Creating new constraint...");
            String createSql = "ALTER TABLE audit_logs ADD CONSTRAINT audit_logs_action_check " +
                             "CHECK (action IN ('CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGIN_SUCCESS', " +
                             "'LOGOUT', 'LOGIN_FAILED', 'PASSWORD_CHANGE', 'ROLE_CHANGE', " +
                             "'ACCOUNT_ENABLED', 'ACCOUNT_DISABLED', 'VIEW', 'EXPORT', 'IMPORT'))";
            
            try (PreparedStatement stmt = connection.prepareStatement(createSql)) {
                stmt.executeUpdate();
                System.out.println("New constraint created successfully!");
            }

            System.out.println("Constraint fix completed. The OAuth2 login should now work properly.");
            
        } catch (SQLException e) {
            System.err.println("Error fixing constraint: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
