package com.typemaster.dao;

import com.typemaster.exception.DatabaseException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.TypingPassage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for TypingPassage records.
 */
public class PassageDAO implements Repository<TypingPassage, Integer> {

    private final DatabaseManager dbManager;

    public PassageDAO() {
        this(DatabaseManager.getInstance());
    }

    public PassageDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public TypingPassage save(TypingPassage passage) throws DatabaseException {
        String sql = "INSERT INTO passages (title, passage_text, difficulty, created_by) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, passage.getTitle());
            ps.setString(2, passage.getPassageText());
            ps.setString(3, passage.getDifficulty().name());
            if (passage.getCreatedBy() != null && passage.getCreatedBy() > 0) {
                ps.setInt(4, passage.getCreatedBy());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    passage.setPassageId(keys.getInt(1));
                }
            }
            return passage;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save passage: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<TypingPassage> findById(Integer id) throws DatabaseException {
        String sql = "SELECT passage_id, title, passage_text, difficulty, created_by, created_at FROM passages WHERE passage_id = ?";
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
            throw new DatabaseException("Failed to find passage: " + e.getMessage(), e);
        }
    }

    public List<TypingPassage> findByDifficulty(Difficulty difficulty) throws DatabaseException {
        String sql = "SELECT passage_id, title, passage_text, difficulty, created_by, created_at FROM passages WHERE difficulty = ? ORDER BY passage_id";
        List<TypingPassage> results = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, difficulty.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load passages by difficulty: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TypingPassage> findAll() throws DatabaseException {
        String sql = "SELECT passage_id, title, passage_text, difficulty, created_by, created_at FROM passages ORDER BY difficulty, passage_id";
        List<TypingPassage> results = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load passages: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) throws DatabaseException {
        String sql = "DELETE FROM passages WHERE passage_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete passage: " + e.getMessage(), e);
        }
    }

    private TypingPassage mapRow(ResultSet rs) throws SQLException {
        TypingPassage passage = new TypingPassage();
        passage.setPassageId(rs.getInt("passage_id"));
        passage.setTitle(rs.getString("title"));
        passage.setPassageText(rs.getString("passage_text"));
        passage.setDifficulty(Difficulty.fromString(rs.getString("difficulty")));
        int createdBy = rs.getInt("created_by");
        passage.setCreatedBy(rs.wasNull() ? null : createdBy);
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            passage.setCreatedAt(ts.toLocalDateTime());
        }
        return passage;
    }
}
