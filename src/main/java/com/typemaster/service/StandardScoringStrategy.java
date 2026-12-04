package com.typemaster.service;

import com.typemaster.util.AppConstants;

/**
 * Standard Net WPM strategy:
 * Net WPM = correctChars / (5 * elapsedMinutes).
 */
public class StandardScoringStrategy extends AbstractScoringStrategy {

    @Override
    public String getName() {
        return "Standard (Net WPM)";
    }

    @Override
    public String getDescription() {
        return "Measures speed from correctly typed characters per 5-character word.";
    }

    @Override
    public double calculateNetWpm(int correctChars, int incorrectChars, int totalChars, double elapsedMinutes) {
        if (correctChars <= 0 || elapsedMinutes <= 0.0) {
            return 0.0;
        }
        double wpm = correctChars / (AppConstants.CHARS_PER_WORD * elapsedMinutes);
        return roundOneDecimal(Math.max(0.0, wpm));
    }

    @Override
    public String toString() {
        return getName();
    }
}
