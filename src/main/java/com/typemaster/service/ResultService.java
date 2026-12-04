package com.typemaster.service;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.dao.ResultDAO;
import com.typemaster.dao.ResultRepository;
import com.typemaster.exception.DatabaseException;
import com.typemaster.model.LeaderboardEntry;
import com.typemaster.model.TestResult;
import com.typemaster.model.User;
import com.typemaster.model.UserStats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates saving and querying TestResult records with graceful offline/guest handling.
 */
public class ResultService {

    private final ResultRepository resultRepository;
    private final DatabaseManager dbManager;

    public ResultService() {
        this(new ResultDAO(), DatabaseManager.getInstance());
    }

    public ResultService(ResultRepository resultRepository, DatabaseManager dbManager) {
        this.resultRepository = resultRepository;
        this.dbManager = dbManager;
    }

    /**
     * Persists a result when the user is registered and MySQL is available.
     * Detects whether the result is a new personal best.
     */
    public TestResult recordResult(User user, TestResult result, List<TestResult> sessionHistory) {
        if (result == null) {
            return null;
        }
        if (user != null && !user.isGuest() && user.getUserId() > 0 && dbManager.isAvailable()) {
            try {
                UserStats priorStats = resultRepository.findUserStats(user.getUserId());
                boolean isNewBest = result.getWpm() > 0
                        && (priorStats.getTestsCompleted() == 0 || result.getWpm() > priorStats.getBestWpm());
                result.setPersonalBest(isNewBest);
                return resultRepository.save(result);
            } catch (DatabaseException ignored) {
                result.setPersisted(false);
            }
        } else {
            double priorBest = sessionHistory.stream()
                    .mapToDouble(TestResult::getWpm)
                    .max()
                    .orElse(0.0);
            result.setPersonalBest(result.getWpm() > 0 && (sessionHistory.isEmpty() || result.getWpm() > priorBest));
            result.setPersisted(false);
        }
        return result;
    }

    public UserStats getUserStats(User user, List<TestResult> sessionHistory) {
        if (user != null && !user.isGuest() && user.getUserId() > 0 && dbManager.isAvailable()) {
            try {
                return resultRepository.findUserStats(user.getUserId());
            } catch (DatabaseException ignored) {
                // Fall back to session history
            }
        }
        if (sessionHistory == null || sessionHistory.isEmpty()) {
            return UserStats.empty();
        }
        double bestWpm = sessionHistory.stream().mapToDouble(TestResult::getWpm).max().orElse(0.0);
        double bestAcc = sessionHistory.stream().mapToDouble(TestResult::getAccuracy).max().orElse(0.0);
        double avgWpm = sessionHistory.stream().mapToDouble(TestResult::getWpm).average().orElse(0.0);
        return new UserStats(
                roundOneDecimal(bestWpm),
                roundOneDecimal(bestAcc),
                roundOneDecimal(avgWpm),
                sessionHistory.size()
        );
    }

    public List<TestResult> getUserHistory(User user, List<TestResult> sessionHistory) {
        if (user != null && !user.isGuest() && user.getUserId() > 0 && dbManager.isAvailable()) {
            try {
                return resultRepository.findByUserId(user.getUserId());
            } catch (DatabaseException ignored) {
                // Fall back to session history
            }
        }
        if (sessionHistory == null) {
            return List.of();
        }
        List<TestResult> reversed = new ArrayList<>(sessionHistory);
        Collections.reverse(reversed);
        return reversed;
    }

    public List<LeaderboardEntry> getLeaderboard(int limit) {
        if (dbManager.isAvailable()) {
            try {
                return resultRepository.findLeaderboard(limit);
            } catch (DatabaseException ignored) {
                return List.of();
            }
        }
        return List.of();
    }

    private static double roundOneDecimal(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
