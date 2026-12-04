package com.typemaster.service;

/**
 * Strategy interface for calculating typing speed and accuracy metrics.
 * Demonstrates interfaces and polymorphism.
 */
public interface ScoringStrategy {

    String getName();

    String getDescription();

    double calculateNetWpm(int correctChars, int incorrectChars, int totalChars, double elapsedMinutes);

    double calculateGrossWpm(int totalChars, double elapsedMinutes);

    double calculateAccuracy(int correctChars, int totalChars);
}
