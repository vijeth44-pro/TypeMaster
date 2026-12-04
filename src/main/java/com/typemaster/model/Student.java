package com.typemaster.model;

/**
 * Standard registered learner/student user.
 */
public class Student extends User {

    public Student(int userId, String username, String email, String passwordHash) {
        super(userId, username, email, passwordHash, UserRole.STUDENT);
    }

    public Student(int userId, String username) {
        super(userId, username, UserRole.STUDENT);
    }

    @Override
    public String showDashboard() {
        return "Welcome back, " + getUsername() + "! Ready to improve your typing?";
    }

    @Override
    public boolean canManagePassages() {
        return false;
    }
}
