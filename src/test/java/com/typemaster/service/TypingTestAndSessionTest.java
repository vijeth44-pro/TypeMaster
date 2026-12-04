package com.typemaster.service;

import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.model.Admin;
import com.typemaster.model.Difficulty;
import com.typemaster.model.GuestUser;
import com.typemaster.model.Student;
import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypingTestAndSessionTest {

    @Test
    void userPolymorphismBehavesPerRole() {
        User student = new Student(1, "bob");
        User admin = new Admin(2, "carol");
        User guest = new GuestUser();

        assertFalse(student.canManagePassages());
        assertFalse(student.isGuest());
        assertTrue(student.showDashboard().contains("bob"));

        assertTrue(admin.canManagePassages());
        assertFalse(admin.isGuest());
        assertTrue(admin.showDashboard().contains("Admin"));

        assertFalse(guest.canManagePassages());
        assertTrue(guest.isGuest());
    }

    @Test
    void overloadedTypingTestCreatesSessionAndCompletesOnFullPassage() throws PassageNotFoundException {
        TypingPassage p1 = new TypingPassage(1, "Intro", "java oop", Difficulty.EASY);
        TypingTest typingTest = new TypingTest(List.of(p1), 30);

        TestSession session = typingTest.startSession(new GuestUser(), Difficulty.EASY);
        assertFalse(session.getTimerManager().hasStarted());

        session.updateTypedText("java ");
        assertTrue(session.getTimerManager().hasStarted());
        assertFalse(session.isCompleted());

        // Introduce mistake then fix, then finish passage
        session.updateTypedText("java x");
        assertEquals(1, session.getMistakeEvents());

        session.updateTypedText("java oop");
        assertTrue(session.isPassageCompleted());
        assertTrue(session.isCompleted());

        TestResult result = session.completeSession();
        assertNotNull(result);
        assertEquals(8, result.getCorrectChars());
        assertEquals(0, result.getIncorrectChars());
        assertEquals(1, result.getErrorCount());
    }

    @Test
    void missingDifficultyPassageThrowsPassageNotFoundException() {
        TypingPassage p1 = new TypingPassage(1, "Easy Only", "simple text here", Difficulty.EASY);
        TypingTest typingTest = new TypingTest(List.of(p1));

        assertThrows(PassageNotFoundException.class,
                () -> typingTest.startSession(new GuestUser(), Difficulty.HARD));
    }

    @Test
    void bundledPassagesLoadWithoutDatabase() {
        PassageService service = new PassageService();
        List<TypingPassage> all = service.loadBundledPassages();
        assertTrue(all.size() >= 9);
    }
}
