package com.typemaster.service;

import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;

import java.time.LocalDateTime;

/**
 * Compares typed input against the reference passage and computes WPM, accuracy, and errors.
 */
public class ResultCalculator {

    private final ScoringStrategy scoringStrategy;

    public ResultCalculator() {
        this(new StandardScoringStrategy());
    }

    public ResultCalculator(ScoringStrategy scoringStrategy) {
        this.scoringStrategy = scoringStrategy == null ? new StandardScoringStrategy() : scoringStrategy;
    }

    public ScoringStrategy getScoringStrategy() {
        return scoringStrategy;
    }

    /**
     * Immutable snapshot of live typing metrics during an active session.
     */
    public static final class TypingMetrics {
        private final int correctChars;
        private final int incorrectChars;
        private final int totalChars;
        private final double netWpm;
        private final double grossWpm;
        private final double accuracy;

        public TypingMetrics(int correctChars, int incorrectChars, int totalChars,
                             double netWpm, double grossWpm, double accuracy) {
            this.correctChars = correctChars;
            this.incorrectChars = incorrectChars;
            this.totalChars = totalChars;
            this.netWpm = netWpm;
            this.grossWpm = grossWpm;
            this.accuracy = accuracy;
        }

        public int getCorrectChars() {
            return correctChars;
        }

        public int getIncorrectChars() {
            return incorrectChars;
        }

        public int getTotalChars() {
            return totalChars;
        }

        public double getNetWpm() {
            return netWpm;
        }

        public double getGrossWpm() {
            return grossWpm;
        }

        public double getAccuracy() {
            return accuracy;
        }
    }

    public TypingMetrics evaluate(String expectedText, String typedText, double elapsedMinutes) {
        String expected = expectedText == null ? "" : expectedText;
        String typed = typedText == null ? "" : typedText;

        int totalTyped = typed.length();
        int correct = 0;
        int incorrect = 0;

        for (int i = 0; i < totalTyped; i++) {
            if (i < expected.length() && typed.charAt(i) == expected.charAt(i)) {
                correct++;
            } else {
                incorrect++;
            }
        }

        // Prevent artificially inflated WPM spikes during the very first fraction of a second
        double safeMinutes = totalTyped == 0 ? 0.0 : Math.max(elapsedMinutes, 1.0 / 60.0);
        double netWpm = scoringStrategy.calculateNetWpm(correct, incorrect, totalTyped, safeMinutes);
        double grossWpm = scoringStrategy.calculateGrossWpm(totalTyped, safeMinutes);
        double accuracy = scoringStrategy.calculateAccuracy(correct, totalTyped);

        return new TypingMetrics(correct, incorrect, totalTyped, netWpm, grossWpm, accuracy);
    }

    public TestResult buildResult(User user,
                                  TypingPassage passage,
                                  int durationSeconds,
                                  double elapsedSeconds,
                                  String typedText,
                                  int totalMistakeEvents) {
        double clampedElapsed = Math.max(elapsedSeconds, 0.5);
        double elapsedMinutes = clampedElapsed / 60.0;
        String expected = passage == null ? "" : passage.getPassageText();

        String typed = typedText == null ? "" : typedText;
        int totalTyped = typed.length();
        int correct = 0;
        int incorrect = 0;
        for (int i = 0; i < totalTyped; i++) {
            if (i < expected.length() && typed.charAt(i) == expected.charAt(i)) {
                correct++;
            } else {
                incorrect++;
            }
        }

        double netWpm = scoringStrategy.calculateNetWpm(correct, incorrect, totalTyped, elapsedMinutes);
        double grossWpm = scoringStrategy.calculateGrossWpm(totalTyped, elapsedMinutes);
        double accuracy = scoringStrategy.calculateAccuracy(correct, totalTyped);

        TestResult result = new TestResult();
        result.setUserId(user == null ? 0 : user.getUserId());
        result.setUsername(user == null ? "Guest" : user.getUsername());
        if (passage != null) {
            result.setPassageId(passage.getPassageId());
            result.setPassageTitle(passage.getTitle());
            result.setDifficulty(passage.getDifficulty());
        }
        result.setDurationSeconds(durationSeconds);
        result.setElapsedSeconds(clampedElapsed);
        result.setWpm(netWpm);
        result.setGrossWpm(grossWpm);
        result.setAccuracy(accuracy);
        result.setCorrectChars(correct);
        result.setIncorrectChars(incorrect);
        result.setTotalChars(totalTyped);
        result.setErrorCount(Math.max(incorrect, totalMistakeEvents));
        result.setScoringMode(scoringStrategy.getName());
        result.setTestDate(LocalDateTime.now());
        return result;
    }
}
