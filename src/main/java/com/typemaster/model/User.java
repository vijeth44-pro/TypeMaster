package com.typemaster.model;

/**
 * Abstract base class representing a TypeMaster user.
 * Demonstrates abstraction, encapsulation, inheritance, and polymorphism.
 */
public abstract class User {

    private int userId;
    private String username;
    private String email;
    private String passwordHash;
    private final UserRole role;

    protected User(int userId, String username, String email, String passwordHash, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    protected User(int userId, String username, UserRole role) {
        this(userId, username, "", "", role);
    }

    /**
     * Returns a role-specific dashboard welcome summary.
     * Subclasses override this method to demonstrate runtime polymorphism.
     */
    public abstract String showDashboard();

    /**
     * Indicates whether this user has permission to manage typing passages.
     */
    public abstract boolean canManagePassages();

    public boolean isGuest() {
        return role == UserRole.GUEST;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return username + " (" + role.getDisplayName() + ")";
    }
}
