package com.typemaster.service;

import com.typemaster.util.AppConstants;

/**
 * Strict scoring strategy that subtracts unfixed mistakes from Net WPM.
 */
public class StrictAccuracyScoringStrategy extends AbstractScoringStrategy {

    @Override
    public String getName() {
        return "Strict Accuracy";
    }

    @Override
    public String getDescription() {
        return "Penalizes unfixed errors by subtracting incorrect characters from score.";
    }

    @Override
    public double calculateNetWpm(int correctChars, int incorrectChars, int totalChars, double elapsedMinutes) {
        if (elapsedMinutes <= 0.0 || totalChars <= 0) {
            return 0.0;
        }
        int effectiveChars = Math.max(0, correctChars - incorrectChars);
        double wpm = effectiveChars / (AppConstants.CHARS_PER_WORD * elapsedMinutes);
        return roundOneDecimal(wpm);
    }

    @Override
    public String toString() {
        return getName();
    }
}
