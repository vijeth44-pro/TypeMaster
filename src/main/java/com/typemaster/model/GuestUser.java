package com.typemaster.model;

/**
 * Ephemeral guest user who can take typing tests without registration or DB persistence.
 */
public class GuestUser extends User {

    public GuestUser() {
        super(0, "Guest", UserRole.GUEST);
    }

    @Override
    public String showDashboard() {
        return "Guest Mode — Practice freely! Sign in to save results to your history.";
    }

    @Override
    public boolean canManagePassages() {
        return false;
    }
}
