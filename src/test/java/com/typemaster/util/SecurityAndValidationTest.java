package com.typemaster.util;

import com.typemaster.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityAndValidationTest {

    @Test
    void passwordHasherGeneratesSaltedHashAndVerifiesCorrectly() {
        String raw = "SecretPass123!";
        String hash1 = PasswordHasher.hash(raw);
        String hash2 = PasswordHasher.hash(raw);

        assertNotEquals(raw, hash1);
        assertNotEquals(hash1, hash2); // unique random salt per hash
        assertTrue(PasswordHasher.verify(raw, hash1));
        assertTrue(PasswordHasher.verify(raw, hash2));
        assertFalse(PasswordHasher.verify("WrongPass", hash1));
    }

    @Test
    void inputValidatorEnforcesUsernameEmailPasswordAndPassageRules() {
        assertDoesNotThrow(() -> InputValidator.validateUsername("alice_01"));
        assertDoesNotThrow(() -> InputValidator.validateEmail("alice@example.com"));
        assertDoesNotThrow(() -> InputValidator.validatePassword("strongPass"));
        assertDoesNotThrow(() -> InputValidator.validatePassage("Title", "This passage has more than twenty five characters."));

        assertThrows(ValidationException.class, () -> InputValidator.validateUsername("ab"));
        assertThrows(ValidationException.class, () -> InputValidator.validateUsername("bad user!"));
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("not-an-email"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePassword("123"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePassage("Title", "Too short"));
    }
}
