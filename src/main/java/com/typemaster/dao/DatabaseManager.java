package com.typemaster.dao;

import com.typemaster.exception.DatabaseException;
import com.typemaster.util.AppConstants;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Central JDBC connection manager for MySQL.
 * Reads configuration from db.properties or environment variables and supports safe schema initialization.
 */
public class DatabaseManager {

    private static DatabaseManager instance;

    private final String jdbcUrl;
    private final String username;
    private final String password;
    private boolean available;
    private String lastErrorMessage = "";

    private DatabaseManager() {
        Properties props = loadProperties();
        String envUrl = System.getenv("TYPEMASTER_DB_URL");
        String envUser = System.getenv("TYPEMASTER_DB_USER");
        String envPass = System.getenv("TYPEMASTER_DB_PASSWORD");

        this.jdbcUrl = firstNonBlank(envUrl, props.getProperty("db.url"), AppConstants.DEFAULT_DB_URL);
        this.username = firstNonBlank(envUser, props.getProperty("db.user"), AppConstants.DEFAULT_DB_USER);
        this.password = envPass != null ? envPass : props.getProperty("db.password", AppConstants.DEFAULT_DB_PASSWORD);
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
            available = true;
            lastErrorMessage = "";
            return conn;
        } catch (SQLException e) {
            available = false;
            lastErrorMessage = e.getMessage();
            throw new DatabaseException("Unable to connect to MySQL database: " + e.getMessage(), e);
        }
    }

    /**
     * Checks connectivity and creates database tables + seed passages if missing.
     * Never throws; updates availability status for graceful offline fallback.
     */
    public boolean initializeIfAvailable() {
        try {
            ensureDatabaseExists();
            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS users (
                            user_id INT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(50) NOT NULL UNIQUE,
                            email VARCHAR(120) NOT NULL UNIQUE,
                            password_hash VARCHAR(255) NOT NULL,
                            role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                        )
                        """);

                stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS passages (
                            passage_id INT AUTO_INCREMENT PRIMARY KEY,
                            title VARCHAR(100) NOT NULL,
                            passage_text TEXT NOT NULL,
                            difficulty ENUM('EASY', 'MEDIUM', 'HARD') NOT NULL,
                            created_by INT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_passages_user
                                FOREIGN KEY (created_by) REFERENCES users(user_id)
                                ON DELETE SET NULL
                        )
                        """);

                stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS test_results (
                            result_id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT NOT NULL,
                            passage_id INT NOT NULL,
                            duration_seconds INT NOT NULL,
                            wpm DOUBLE NOT NULL,
                            gross_wpm DOUBLE NOT NULL DEFAULT 0,
                            accuracy DOUBLE NOT NULL,
                            correct_chars INT NOT NULL DEFAULT 0,
                            incorrect_chars INT NOT NULL DEFAULT 0,
                            total_chars INT NOT NULL DEFAULT 0,
                            error_count INT NOT NULL,
                            test_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_results_user
                                FOREIGN KEY (user_id) REFERENCES users(user_id)
                                ON DELETE CASCADE,
                            CONSTRAINT fk_results_passage
                                FOREIGN KEY (passage_id) REFERENCES passages(passage_id)
                                ON DELETE CASCADE
                        )
                        """);

                seedDefaultPassagesIfEmpty(stmt);
                available = true;
                lastErrorMessage = "";
                return true;
            }
        } catch (Exception e) {
            available = false;
            lastErrorMessage = e.getMessage();
            return false;
        }
    }

    private void ensureDatabaseExists() throws SQLException {
        // Attempt connecting to server root URL to create database 'typemaster' if absent
        int dbPathIndex = jdbcUrl.indexOf("/typemaster");
        if (dbPathIndex > 0) {
            String baseServerUrl = jdbcUrl.substring(0, dbPathIndex)
                    + "/"
                    + (jdbcUrl.contains("?") ? jdbcUrl.substring(jdbcUrl.indexOf('?')) : "");
            try (Connection serverConn = DriverManager.getConnection(baseServerUrl, username, password);
                 Statement stmt = serverConn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS typemaster CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
        }
    }

    private void seedDefaultPassagesIfEmpty(Statement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM passages")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        stmt.executeUpdate("""
                INSERT INTO passages (title, passage_text, difficulty) VALUES
                ('Morning Routine', 'The sun rises early over the quiet town. Birds sing softly in the tall green trees while people wake up to start a fresh new day with a warm cup of tea and a calm mind.', 'EASY'),
                ('Simple Habits', 'Good habits grow slowly when you practice every single day. Keep your eyes on the screen, let your fingers rest lightly on the home row, and focus on steady rhythm rather than rushing.', 'EASY'),
                ('A Walk in the Park', 'Walking along the stone path after rain brings cool air and fresh scents. Children laugh near the wooden bridge as small boats drift gently across the clear pond.', 'EASY'),
                ('Object-Oriented Design', 'Object-oriented programming organizes software around reusable classes and objects rather than isolated functions. Encapsulation protects internal state, inheritance shares common behavior, and polymorphism lets different implementations respond cleanly through a shared interface.', 'MEDIUM'),
                ('Database Reliability', 'Relational databases preserve data integrity through primary keys, foreign keys, and well-structured transactions. Using prepared statements in JDBC prevents SQL injection vulnerabilities while keeping queries both predictable and maintainable.', 'MEDIUM'),
                ('Deliberate Practice', 'Consistent typing speed develops from muscle memory, posture, and visual focus ahead of the cursor. Instead of glancing down at the keyboard after every error, pause briefly, recognize the finger placement, and maintain an even cadence across punctuation marks.', 'MEDIUM'),
                ('Concurrency and Timing', 'Accurate performance benchmarks rely on monotonic clocks such as System.nanoTime() rather than wall-clock timestamps, because scheduler jitter, garbage collection pauses, or operating system clock adjustments can skew naive countdown loops in interactive desktop software.', 'HARD'),
                ('Algorithms and Complexity', 'Evaluating algorithm efficiency requires analyzing both worst-case time complexity O(n log n) and auxiliary space trade-offs. Balanced search trees, hash tables with low load factors, and cache-friendly arrays each excel under distinct workload constraints.', 'HARD'),
                ('Clean Architecture', 'Decoupling presentation controllers from domain services and persistence gateways enables independent unit testing without spinning up a graphical runtime or live database server. Clear boundaries reduce regression risk whenever requirements evolve.', 'HARD')
                """);
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
            // Fall back to default constants
        }
        return props;
    }

    private static String firstNonBlank(String a, String b, String fallback) {
        if (a != null && !a.trim().isEmpty()) {
            return a.trim();
        }
        if (b != null && !b.trim().isEmpty()) {
            return b.trim();
        }
        return fallback;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}
