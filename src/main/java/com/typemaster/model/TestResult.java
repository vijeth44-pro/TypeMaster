package com.typemaster.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Encapsulates the calculated outcome of a completed typing test.
 */
public class TestResult {

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int resultId;
    private int userId;
    private String username;
    private int passageId;
    private String passageTitle;
    private Difficulty difficulty;
    private int durationSeconds;
    private double elapsedSeconds;
    private double wpm;
    private double grossWpm;
    private double accuracy;
    private int correctChars;
    private int incorrectChars;
    private int totalChars;
    private int errorCount;
    private String scoringMode;
    private LocalDateTime testDate;
    private boolean personalBest;
    private boolean persisted;

    public TestResult() {
        this.testDate = LocalDateTime.now();
    }

    public String getFormattedDate() {
        return testDate == null ? "-" : testDate.format(DISPLAY_FORMATTER);
    }

    public String getFormattedDuration() {
        int mins = durationSeconds / 60;
        int secs = durationSeconds % 60;
        if (mins > 0 && secs == 0) {
            return mins + " min";
        }
        return durationSeconds + " sec";
    }

    public String getFormattedElapsedTime() {
        int rounded = (int) Math.round(elapsedSeconds);
        int mins = rounded / 60;
        int secs = rounded % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public String getDifficultyLabel() {
        return difficulty == null ? "-" : difficulty.getDisplayName();
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getPassageId() {
        return passageId;
    }

    public void setPassageId(int passageId) {
        this.passageId = passageId;
    }

    public String getPassageTitle() {
        return passageTitle;
    }

    public void setPassageTitle(String passageTitle) {
        this.passageTitle = passageTitle;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    public void setElapsedSeconds(double elapsedSeconds) {
        this.elapsedSeconds = elapsedSeconds;
    }

    public double getWpm() {
        return wpm;
    }

    public void setWpm(double wpm) {
        this.wpm = wpm;
    }

    public double getGrossWpm() {
        return grossWpm;
    }

    public void setGrossWpm(double grossWpm) {
        this.grossWpm = grossWpm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public int getCorrectChars() {
        return correctChars;
    }

    public void setCorrectChars(int correctChars) {
        this.correctChars = correctChars;
    }

    public int getIncorrectChars() {
        return incorrectChars;
    }

    public void setIncorrectChars(int incorrectChars) {
        this.incorrectChars = incorrectChars;
    }

    public int getTotalChars() {
        return totalChars;
    }

    public void setTotalChars(int totalChars) {
        this.totalChars = totalChars;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public String getScoringMode() {
        return scoringMode;
    }

    public void setScoringMode(String scoringMode) {
        this.scoringMode = scoringMode;
    }

    public LocalDateTime getTestDate() {
        return testDate;
    }

    public void setTestDate(LocalDateTime testDate) {
        this.testDate = testDate;
    }

    public boolean isPersonalBest() {
        return personalBest;
    }

    public void setPersonalBest(boolean personalBest) {
        this.personalBest = personalBest;
    }

    public boolean isPersisted() {
        return persisted;
    }

    public void setPersisted(boolean persisted) {
        this.persisted = persisted;
    }
}
