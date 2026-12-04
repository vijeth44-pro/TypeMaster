package com.typemaster.model;

/**
 * Summary statistics for a user's typing performance history.
 */
public class UserStats {

    private final double bestWpm;
    private final double bestAccuracy;
    private final double averageWpm;
    private final int testsCompleted;

    public UserStats(double bestWpm, double bestAccuracy, double averageWpm, int testsCompleted) {
        this.bestWpm = bestWpm;
        this.bestAccuracy = bestAccuracy;
        this.averageWpm = averageWpm;
        this.testsCompleted = testsCompleted;
    }

    public static UserStats empty() {
        return new UserStats(0.0, 0.0, 0.0, 0);
    }

    public double getBestWpm() {
        return bestWpm;
    }

    public double getBestAccuracy() {
        return bestAccuracy;
    }

    public double getAverageWpm() {
        return averageWpm;
    }

    public int getTestsCompleted() {
        return testsCompleted;
    }
}
