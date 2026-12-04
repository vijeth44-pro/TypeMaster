package com.typemaster.service;

import com.typemaster.model.Difficulty;
import com.typemaster.model.Student;
import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultCalculatorTest {

    @Test
    void standardStrategyMatchesSpecificationExample() {
        // Spec example: 1 minute, 250 characters typed, 240 correct -> 48 Net WPM, 96% accuracy, 10 incorrect
        ScoringStrategy strategy = new StandardScoringStrategy();
        assertEquals(48.0, strategy.calculateNetWpm(240, 10, 250, 1.0));
        assertEquals(50.0, strategy.calculateGrossWpm(250, 1.0));
        assertEquals(96.0, strategy.calculateAccuracy(240, 250));
    }

    @Test
    void strictStrategyPenalizesIncorrectCharacters() {
        ScoringStrategy strict = new StrictAccuracyScoringStrategy();
        // (240 - 10) / 5 = 46.0 Net WPM
        assertEquals(46.0, strict.calculateNetWpm(240, 10, 250, 1.0));
        // Never goes negative
        assertEquals(0.0, strict.calculateNetWpm(5, 20, 25, 1.0));
    }

    @Test
    void evaluateExactMatchProduces100PercentAccuracy() {
        ResultCalculator calculator = new ResultCalculator(new StandardScoringStrategy());
        String expected = "The quick brown fox jumps over the lazy dog.";
        ResultCalculator.TypingMetrics metrics = calculator.evaluate(expected, expected, 1.0);

        assertEquals(expected.length(), metrics.getCorrectChars());
        assertEquals(0, metrics.getIncorrectChars());
        assertEquals(100.0, metrics.getAccuracy());
        assertTrue(metrics.getNetWpm() > 0.0);
    }

    @Test
    void buildResultTracksCorrectIncorrectAndErrors() {
        ResultCalculator calculator = new ResultCalculator(new StandardScoringStrategy());
        Student student = new Student(1, "alice");
        TypingPassage passage = new TypingPassage(10, "Sample", "hello world", Difficulty.EASY);

        // 'hello worlx' -> 10 correct, 1 incorrect
        TestResult result = calculator.buildResult(student, passage, 60, 30.0, "hello worlx", 2);

        assertEquals(10, result.getCorrectChars());
        assertEquals(1, result.getIncorrectChars());
        assertEquals(11, result.getTotalChars());
        assertEquals(2, result.getErrorCount());
        assertEquals(90.9, result.getAccuracy());
        assertEquals(4.0, result.getWpm()); // 10 / (5 * 0.5 min) = 4.0
    }
}
