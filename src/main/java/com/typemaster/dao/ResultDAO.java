package com.typemaster.dao;

import com.typemaster.exception.DatabaseException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.LeaderboardEntry;
import com.typemaster.model.TestResult;
import com.typemaster.model.UserStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of ResultRepository for storing and querying typing performance records.
 */
public class ResultDAO implements ResultRepository {

    private final DatabaseManager dbManager;

    public ResultDAO() {
        this(DatabaseManager.getInstance());
    }

    public ResultDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public TestResult save(TestResult result) throws DatabaseException {
        String sql = """
                INSERT INTO test_results
                (user_id, passage_id, duration_seconds, wpm, gross_wpm, accuracy,
                 correct_chars, incorrect_chars, total_chars, error_count, test_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, result.getUserId());
            ps.setInt(2, result.getPassageId());
            ps.setInt(3, result.getDurationSeconds());
            ps.setDouble(4, result.getWpm());
            ps.setDouble(5, result.getGrossWpm());
            ps.setDouble(6, result.getAccuracy());
            ps.setInt(7, result.getCorrectChars());
            ps.setInt(8, result.getIncorrectChars());
            ps.setInt(9, result.getTotalChars());
            ps.setInt(10, result.getErrorCount());
            ps.setTimestamp(11, Timestamp.valueOf(result.getTestDate()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    result.setResultId(keys.getInt(1));
                }
            }
            result.setPersisted(true);
            return result;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save test result: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<TestResult> findById(Integer id) throws DatabaseException {
        String sql = """
                SELECT r.*, u.username, p.title AS passage_title, p.difficulty
                FROM test_results r
                JOIN users u ON r.user_id = u.user_id
                JOIN passages p ON r.passage_id = p.passage_id
                WHERE r.result_id = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find test result: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TestResult> findAll() throws DatabaseException {
        String sql = """
                SELECT r.*, u.username, p.title AS passage_title, p.difficulty
                FROM test_results r
                JOIN users u ON r.user_id = u.user_id
                JOIN passages p ON r.passage_id = p.passage_id
                ORDER BY r.test_date DESC
                """;
        List<TestResult> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load test results: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TestResult> findByUserId(int userId) throws DatabaseException {
        String sql = """
                SELECT r.*, u.username, p.title AS passage_title, p.difficulty
                FROM test_results r
                JOIN users u ON r.user_id = u.user_id
                JOIN passages p ON r.passage_id = p.passage_id
                WHERE r.user_id = ?
                ORDER BY r.test_date DESC
                """;
        List<TestResult> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load user history: " + e.getMessage(), e);
        }
    }

    @Override
    public UserStats findUserStats(int userId) throws DatabaseException {
        String sql = """
                SELECT COALESCE(MAX(wpm), 0) AS best_wpm,
                       COALESCE(MAX(accuracy), 0) AS best_acc,
                       COALESCE(AVG(wpm), 0) AS avg_wpm,
                       COUNT(*) AS total_tests
                FROM test_results
                WHERE user_id = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserStats(
                            roundOneDecimal(rs.getDouble("best_wpm")),
                            roundOneDecimal(rs.getDouble("best_acc")),
                            roundOneDecimal(rs.getDouble("avg_wpm")),
                            rs.getInt("total_tests")
                    );
                }
                return UserStats.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to compute user statistics: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LeaderboardEntry> findLeaderboard(int limit) throws DatabaseException {
        String sql = """
                SELECT u.username,
                       MAX(r.wpm) AS best_wpm,
                       MAX(r.accuracy) AS best_acc,
                       COUNT(r.result_id) AS tests_completed
                FROM test_results r
                JOIN users u ON r.user_id = u.user_id
                GROUP BY u.user_id, u.username
                ORDER BY best_wpm DESC, best_acc DESC
                LIMIT ?
                """;
        List<LeaderboardEntry> entries = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    entries.add(new LeaderboardEntry(
                            rank++,
                            rs.getString("username"),
                            roundOneDecimal(rs.getDouble("best_wpm")),
                            roundOneDecimal(rs.getDouble("best_acc")),
                            rs.getInt("tests_completed")
                    ));
                }
            }
            return entries;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load leaderboard: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) throws DatabaseException {
        String sql = "DELETE FROM test_results WHERE result_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete test result: " + e.getMessage(), e);
        }
    }

    private TestResult mapRow(ResultSet rs) throws SQLException {
        TestResult result = new TestResult();
        result.setResultId(rs.getInt("result_id"));
        result.setUserId(rs.getInt("user_id"));
        result.setUsername(rs.getString("username"));
        result.setPassageId(rs.getInt("passage_id"));
        result.setPassageTitle(rs.getString("passage_title"));
        result.setDifficulty(Difficulty.fromString(rs.getString("difficulty")));
        result.setDurationSeconds(rs.getInt("duration_seconds"));
        result.setWpm(roundOneDecimal(rs.getDouble("wpm")));
        result.setGrossWpm(roundOneDecimal(rs.getDouble("gross_wpm")));
        result.setAccuracy(roundOneDecimal(rs.getDouble("accuracy")));
        result.setCorrectChars(rs.getInt("correct_chars"));
        result.setIncorrectChars(rs.getInt("incorrect_chars"));
        result.setTotalChars(rs.getInt("total_chars"));
        result.setErrorCount(rs.getInt("error_count"));
        Timestamp ts = rs.getTimestamp("test_date");
        if (ts != null) {
            result.setTestDate(ts.toLocalDateTime());
        }
        result.setPersisted(true);
        return result;
    }

    private static double roundOneDecimal(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
