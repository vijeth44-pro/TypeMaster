package com.typemaster.service;

import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;

/**
 * Coordinates a single live typing test attempt using TimerManager and ResultCalculator.
 */
public class TestSession {

    private final User user;
    private final TypingPassage passage;
    private final int durationSeconds;
    private final TimerManager timerManager;
    private final ResultCalculator resultCalculator;

    private String currentTypedText = "";
    private int mistakeEvents = 0;
    private boolean completed = false;

    public TestSession(User user, TypingPassage passage, int durationSeconds, ScoringStrategy scoringStrategy) {
        this.user = user;
        this.passage = passage;
        this.durationSeconds = durationSeconds;
        this.timerManager = new TimerManager();
        this.resultCalculator = new ResultCalculator(scoringStrategy);
    }

    /**
     * Updates typed text, starts timer on first character, and tracks mistake events.
     */
    public ResultCalculator.TypingMetrics updateTypedText(String newText) {
        if (completed) {
            return getCurrentMetrics();
        }
        String safeNewText = newText == null ? "" : newText;
        String expected = passage.getPassageText();

        if (!safeNewText.isEmpty() && !timerManager.hasStarted()) {
            timerManager.start();
        }

        // Count newly typed incorrect keystrokes (even if later backspaced)
        if (safeNewText.length() > currentTypedText.length()) {
            for (int i = currentTypedText.length(); i < safeNewText.length(); i++) {
                if (i >= expected.length() || safeNewText.charAt(i) != expected.charAt(i)) {
                    mistakeEvents++;
                }
            }
        }

        this.currentTypedText = safeNewText;

        if (isPassageCompleted() || timerManager.isTimeUp(durationSeconds)) {
            completeSession();
        }

        return getCurrentMetrics();
    }

    public ResultCalculator.TypingMetrics getCurrentMetrics() {
        double elapsedMinutes = timerManager.getElapsedMinutes();
        return resultCalculator.evaluate(passage.getPassageText(), currentTypedText, elapsedMinutes);
    }

    public boolean isPassageCompleted() {
        String expected = passage.getPassageText();
        return expected != null && !expected.isEmpty() && currentTypedText.length() >= expected.length();
    }

    public boolean shouldEnd() {
        return completed || isPassageCompleted() || timerManager.isTimeUp(durationSeconds);
    }

    public TestResult completeSession() {
        if (!completed) {
            timerManager.stop();
            completed = true;
        }
        double elapsedSeconds = timerManager.hasStarted()
                ? Math.min(durationSeconds, timerManager.getElapsedSeconds())
                : 0.5;
        return resultCalculator.buildResult(
                user,
                passage,
                durationSeconds,
                elapsedSeconds,
                currentTypedText,
                mistakeEvents
        );
    }

    public void reset() {
        timerManager.reset();
        currentTypedText = "";
        mistakeEvents = 0;
        completed = false;
    }

    public User getUser() {
        return user;
    }

    public TypingPassage getPassage() {
        return passage;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public TimerManager getTimerManager() {
        return timerManager;
    }

    public String getCurrentTypedText() {
        return currentTypedText;
    }

    public int getMistakeEvents() {
        return mistakeEvents;
    }

    public boolean isCompleted() {
        return completed;
    }
}
