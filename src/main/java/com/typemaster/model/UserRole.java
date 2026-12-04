package com.typemaster.model;

/**
 * Supported user roles in TypeMaster.
 */
public enum UserRole {
    STUDENT("Student"),
    ADMIN("Admin"),
    GUEST("Guest");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
