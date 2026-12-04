package com.typemaster.service;

import com.typemaster.dao.UserDAO;
import com.typemaster.exception.AuthenticationException;
import com.typemaster.exception.DatabaseException;
import com.typemaster.exception.ValidationException;
import com.typemaster.model.Admin;
import com.typemaster.model.GuestUser;
import com.typemaster.model.Student;
import com.typemaster.model.User;
import com.typemaster.model.UserRole;
import com.typemaster.util.InputValidator;
import com.typemaster.util.PasswordHasher;

import java.util.Optional;

/**
 * Handles user registration, authentication, and guest session creation.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String username, String email, String password, String confirmPassword, UserRole role)
            throws ValidationException, AuthenticationException, DatabaseException {
        InputValidator.validateUsername(username);
        InputValidator.validateEmail(email);
        InputValidator.validatePassword(password);

        if (!password.equals(confirmPassword)) {
            throw new ValidationException("Passwords do not match.");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase();

        if (userDAO.existsByUsername(cleanUsername)) {
            throw new AuthenticationException("Username '" + cleanUsername + "' is already taken.");
        }
        if (userDAO.existsByEmail(cleanEmail)) {
            throw new AuthenticationException("An account with email '" + cleanEmail + "' already exists.");
        }

        String hash = PasswordHasher.hash(password);
        User newUser = (role == UserRole.ADMIN)
                ? new Admin(0, cleanUsername, cleanEmail, hash)
                : new Student(0, cleanUsername, cleanEmail, hash);

        return userDAO.save(newUser);
    }

    public User login(String usernameOrEmail, String password)
            throws ValidationException, AuthenticationException, DatabaseException {
        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            throw new ValidationException("Please enter your username or email.");
        }
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Please enter your password.");
        }

        Optional<User> found = userDAO.findByUsernameOrEmail(usernameOrEmail.trim());
        if (found.isEmpty()) {
            throw new AuthenticationException("Invalid username/email or password.");
        }

        User user = found.get();
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username/email or password.");
        }
        return user;
    }

    public User continueAsGuest() {
        return new GuestUser();
    }

    /**
     * Resets a user's password after verifying both username and registered email match the same account.
     */
    public void resetPassword(String username, String email, String newPassword, String confirmPassword)
            throws ValidationException, AuthenticationException, DatabaseException {
        InputValidator.validateUsername(username);
        InputValidator.validateEmail(email);
        InputValidator.validatePassword(newPassword);

        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("New passwords do not match.");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase();

        Optional<User> found = userDAO.findByUsernameOrEmail(cleanUsername);
        if (found.isEmpty()) {
            throw new AuthenticationException("No account found matching that username and email.");
        }

        User user = found.get();
        if (!user.getUsername().equalsIgnoreCase(cleanUsername)
                || user.getEmail() == null
                || !user.getEmail().equalsIgnoreCase(cleanEmail)) {
            throw new AuthenticationException("Username and registered email do not match our records.");
        }

        String newHash = PasswordHasher.hash(newPassword);
        if (!userDAO.updatePasswordHash(user.getUserId(), newHash)) {
            throw new DatabaseException("Could not update password. Please try again.");
        }
    }
}
