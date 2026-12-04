package com.typemaster.util;

import com.typemaster.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Centralized input validation helpers for registration, login, and passage management.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.-]+$");

    private InputValidator() {
    }

    public static void validateUsername(String username) throws ValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be empty.");
        }
        String trimmed = username.trim();
        if (trimmed.length() < AppConstants.MIN_USERNAME_LENGTH
                || trimmed.length() > AppConstants.MAX_USERNAME_LENGTH) {
            throw new ValidationException(
                    "Username must be between " + AppConstants.MIN_USERNAME_LENGTH
                            + " and " + AppConstants.MAX_USERNAME_LENGTH + " characters.");
        }
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Username may only contain letters, digits, '.', '_', or '-'.");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email address cannot be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < AppConstants.MIN_PASSWORD_LENGTH) {
            throw new ValidationException(
                    "Password must be at least " + AppConstants.MIN_PASSWORD_LENGTH + " characters long.");
        }
    }

    public static void validatePassage(String title, String text) throws ValidationException {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Passage title cannot be empty.");
        }
        if (text == null || text.trim().length() < AppConstants.MIN_PASSAGE_LENGTH) {
            throw new ValidationException(
                    "Passage text must be at least " + AppConstants.MIN_PASSAGE_LENGTH + " characters long.");
        }
    }
}
