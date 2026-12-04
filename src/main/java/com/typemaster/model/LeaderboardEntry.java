package com.typemaster.model;

/**
 * Aggregated user leaderboard entry.
 */
public class LeaderboardEntry {

    private final int rank;
    private final String username;
    private final double bestWpm;
    private final double bestAccuracy;
    private final int testsCompleted;

    public LeaderboardEntry(int rank, String username, double bestWpm, double bestAccuracy, int testsCompleted) {
        this.rank = rank;
        this.username = username;
        this.bestWpm = bestWpm;
        this.bestAccuracy = bestAccuracy;
        this.testsCompleted = testsCompleted;
    }

    public int getRank() {
        return rank;
    }

    public String getUsername() {
        return username;
    }

    public double getBestWpm() {
        return bestWpm;
    }

    public double getBestAccuracy() {
        return bestAccuracy;
    }

    public int getTestsCompleted() {
        return testsCompleted;
    }
}
