package com.typemaster.util;

import com.typemaster.model.Difficulty;
import com.typemaster.model.GuestUser;
import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import com.typemaster.service.ScoringStrategy;
import com.typemaster.service.StandardScoringStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds active user session state across JavaFX controller transitions.
 */
public final class SessionContext {

    private static final SessionContext INSTANCE = new SessionContext();

    private User currentUser = new GuestUser();
    private int selectedDurationSeconds = AppConstants.DURATION_1_MIN;
    private Difficulty selectedDifficulty = Difficulty.MEDIUM;
    private ScoringStrategy selectedScoringStrategy = new StandardScoringStrategy();
    private TypingPassage activePassage;
    private TestResult lastResult;
    private final List<TestResult> sessionHistory = new ArrayList<>();

    private SessionContext() {
    }

    public static SessionContext getInstance() {
        return INSTANCE;
    }

    public void resetForUser(User user) {
        this.currentUser = user == null ? new GuestUser() : user;
        this.lastResult = null;
        this.activePassage = null;
        this.sessionHistory.clear();
    }

    public void addSessionResult(TestResult result) {
        if (result != null) {
            sessionHistory.add(result);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public int getSelectedDurationSeconds() {
        return selectedDurationSeconds;
    }

    public void setSelectedDurationSeconds(int selectedDurationSeconds) {
        this.selectedDurationSeconds = selectedDurationSeconds;
    }

    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    public void setSelectedDifficulty(Difficulty selectedDifficulty) {
        this.selectedDifficulty = selectedDifficulty;
    }

    public ScoringStrategy getSelectedScoringStrategy() {
        return selectedScoringStrategy;
    }

    public void setSelectedScoringStrategy(ScoringStrategy selectedScoringStrategy) {
        this.selectedScoringStrategy = selectedScoringStrategy;
    }

    public TypingPassage getActivePassage() {
        return activePassage;
    }

    public void setActivePassage(TypingPassage activePassage) {
        this.activePassage = activePassage;
    }

    public TestResult getLastResult() {
        return lastResult;
    }

    public void setLastResult(TestResult lastResult) {
        this.lastResult = lastResult;
    }

    public List<TestResult> getSessionHistory() {
        return sessionHistory;
    }
}
