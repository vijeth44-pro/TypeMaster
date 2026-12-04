package com.typemaster.service;

import com.typemaster.dao.UserDAO;
import com.typemaster.exception.AuthenticationException;
import com.typemaster.exception.ValidationException;
import com.typemaster.model.Student;
import com.typemaster.model.User;
import com.typemaster.util.PasswordHasher;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private static class InMemoryUserDAO extends UserDAO {
        private final Map<Integer, User> store = new HashMap<>();
        private int nextId = 1;

        @Override
        public User save(User user) {
            user.setUserId(nextId++);
            store.put(user.getUserId(), user);
            return user;
        }

        @Override
        public Optional<User> findByUsernameOrEmail(String identifier) {
            return store.values().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(identifier)
                            || (u.getEmail() != null && u.getEmail().equalsIgnoreCase(identifier)))
                    .findFirst();
        }

        @Override
        public boolean updatePasswordHash(int userId, String newPasswordHash) {
            User user = store.get(userId);
            if (user == null) {
                return false;
            }
            user.setPasswordHash(newPasswordHash);
            return true;
        }
    }

    @Test
    void resetPasswordSucceedsWhenUsernameAndEmailMatch() throws Exception {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        Student alice = new Student(0, "alice", "alice@example.com", PasswordHasher.hash("oldPass1"));
        dao.save(alice);

        AuthService authService = new AuthService(dao);
        authService.resetPassword("alice", "ALICE@example.com", "newPass99", "newPass99");

        assertFalse(PasswordHasher.verify("oldPass1", alice.getPasswordHash()));
        assertTrue(PasswordHasher.verify("newPass99", alice.getPasswordHash()));

        User loggedIn = authService.login("alice", "newPass99");
        assertEquals("alice", loggedIn.getUsername());
    }

    @Test
    void resetPasswordRejectsMismatchedEmailOrPasswords() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        dao.save(new Student(0, "bob", "bob@example.com", PasswordHasher.hash("secret123")));
        AuthService authService = new AuthService(dao);

        assertThrows(AuthenticationException.class,
                () -> authService.resetPassword("bob", "wrong@example.com", "newPass99", "newPass99"));

        assertThrows(ValidationException.class,
                () -> authService.resetPassword("bob", "bob@example.com", "newPass99", "different"));
    }
}
