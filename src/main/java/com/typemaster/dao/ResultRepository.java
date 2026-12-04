package com.typemaster.dao;

import com.typemaster.exception.DatabaseException;
import com.typemaster.model.LeaderboardEntry;
import com.typemaster.model.TestResult;
import com.typemaster.model.UserStats;

import java.util.List;

/**
 * Repository interface specialized for typing test results, user statistics, and leaderboards.
 */
public interface ResultRepository extends Repository<TestResult, Integer> {

    List<TestResult> findByUserId(int userId) throws DatabaseException;

    UserStats findUserStats(int userId) throws DatabaseException;

    List<LeaderboardEntry> findLeaderboard(int limit) throws DatabaseException;
}
