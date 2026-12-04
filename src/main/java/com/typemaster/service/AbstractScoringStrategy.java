package com.typemaster.service;

import com.typemaster.util.AppConstants;

/**
 * Abstract base implementation sharing standard Gross WPM and Accuracy formulas.
 */
public abstract class AbstractScoringStrategy implements ScoringStrategy {

    @Override
    public double calculateGrossWpm(int totalChars, double elapsedMinutes) {
        if (totalChars <= 0 || elapsedMinutes <= 0.0) {
            return 0.0;
        }
        return roundOneDecimal(totalChars / (AppConstants.CHARS_PER_WORD * elapsedMinutes));
    }

    @Override
    public double calculateAccuracy(int correctChars, int totalChars) {
        if (totalChars <= 0) {
            return 100.0;
        }
        double raw = ((double) correctChars / totalChars) * 100.0;
        return roundOneDecimal(Math.max(0.0, Math.min(100.0, raw)));
    }

    protected final double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
