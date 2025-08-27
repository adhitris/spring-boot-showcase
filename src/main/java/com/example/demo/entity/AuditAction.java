package com.example.demo.entity;

public enum AuditAction {
    CREATE("Create"),
    UPDATE("Update"),
    DELETE("Delete"),
    LOGIN("Login"),
    LOGIN_SUCCESS("Login Success"),
    LOGOUT("Logout"),
    LOGIN_FAILED("Login Failed"),
    PASSWORD_CHANGE("Password Change"),
    ROLE_CHANGE("Role Change"),
    ACCOUNT_ENABLED("Account Enabled"),
    ACCOUNT_DISABLED("Account Disabled"),
    VIEW("View"),
    EXPORT("Export"),
    IMPORT("Import");

    private final String description;

    AuditAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
