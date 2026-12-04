package com.typemaster.service;

import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.GuestUser;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import com.typemaster.util.AppConstants;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * High-level typing test facade managing passage pools and session creation.
 * Demonstrates constructor overloading, method overloading, and Java Collections.
 */
public class TypingTest {

    private final Map<Difficulty, List<TypingPassage>> passagesByDifficulty;
    private final ScoringStrategy defaultScoringStrategy;
    private final int defaultDurationSeconds;
    private final Random random = new Random();

    // Constructor Overloading #1
    public TypingTest(List<TypingPassage> passages) {
        this(passages, AppConstants.DURATION_1_MIN, new StandardScoringStrategy());
    }

    // Constructor Overloading #2
    public TypingTest(List<TypingPassage> passages, int defaultDurationSeconds) {
        this(passages, defaultDurationSeconds, new StandardScoringStrategy());
    }

    // Constructor Overloading #3
    public TypingTest(List<TypingPassage> passages, int defaultDurationSeconds, ScoringStrategy scoringStrategy) {
        this.passagesByDifficulty = new EnumMap<>(Difficulty.class);
        for (Difficulty difficulty : Difficulty.values()) {
            this.passagesByDifficulty.put(difficulty, new ArrayList<>());
        }
        if (passages != null) {
            for (TypingPassage passage : passages) {
                if (passage != null && passage.getDifficulty() != null) {
                    this.passagesByDifficulty.get(passage.getDifficulty()).add(passage);
                }
            }
        }
        this.defaultDurationSeconds = defaultDurationSeconds > 0
                ? defaultDurationSeconds
                : AppConstants.DURATION_1_MIN;
        this.defaultScoringStrategy = scoringStrategy != null
                ? scoringStrategy
                : new StandardScoringStrategy();
    }

    // Method Overloading #1: start session with defaults
    public TestSession startSession(User user, Difficulty difficulty) throws PassageNotFoundException {
        return startSession(user, difficulty, defaultDurationSeconds, defaultScoringStrategy);
    }

    // Method Overloading #2: start session with custom duration
    public TestSession startSession(User user, Difficulty difficulty, int durationSeconds)
            throws PassageNotFoundException {
        return startSession(user, difficulty, durationSeconds, defaultScoringStrategy);
    }

    // Method Overloading #3: start session with custom duration and scoring strategy
    public TestSession startSession(User user, Difficulty difficulty, int durationSeconds, ScoringStrategy strategy)
            throws PassageNotFoundException {
        TypingPassage passage = selectRandomPassage(difficulty);
        User effectiveUser = user == null ? new GuestUser() : user;
        ScoringStrategy effectiveStrategy = strategy == null ? defaultScoringStrategy : strategy;
        return new TestSession(effectiveUser, passage, durationSeconds, effectiveStrategy);
    }

    public TypingPassage selectRandomPassage(Difficulty difficulty) throws PassageNotFoundException {
        Difficulty target = difficulty == null ? Difficulty.MEDIUM : difficulty;
        List<TypingPassage> candidates = passagesByDifficulty.get(target);
        if (candidates == null || candidates.isEmpty()) {
            throw new PassageNotFoundException("No typing passages available for difficulty: " + target.getDisplayName());
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    public List<TypingPassage> getPassages(Difficulty difficulty) {
        return new ArrayList<>(passagesByDifficulty.getOrDefault(difficulty, List.of()));
    }
}
