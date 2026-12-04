package com.typemaster.model;

/**
 * Administrator user capable of practicing typing tests and managing passages.
 */
public class Admin extends User {

    public Admin(int userId, String username, String email, String passwordHash) {
        super(userId, username, email, passwordHash, UserRole.ADMIN);
    }

    public Admin(int userId, String username) {
        super(userId, username, UserRole.ADMIN);
    }

    @Override
    public String showDashboard() {
        return "Admin Workspace (" + getUsername() + ") — Practice typing or manage passages.";
    }

    @Override
    public boolean canManagePassages() {
        return true;
    }
}
