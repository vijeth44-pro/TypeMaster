-- TypeMaster MySQL Database Schema and Sample Data
-- Database: typemaster

CREATE DATABASE IF NOT EXISTS typemaster
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE typemaster;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Passages Table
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
);

-- 3. TestResults Table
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
);

-- Indexes for faster history and leaderboard queries
CREATE INDEX idx_results_user_date ON test_results(user_id, test_date DESC);
CREATE INDEX idx_results_wpm ON test_results(wpm DESC);

-- Seed sample passages across Easy, Medium, and Hard difficulties
INSERT INTO passages (title, passage_text, difficulty)
SELECT * FROM (
    SELECT 'Morning Routine' AS title,
           'The sun rises early over the quiet town. Birds sing softly in the tall green trees while people wake up to start a fresh new day with a warm cup of tea and a calm mind.' AS passage_text,
           'EASY' AS difficulty
    UNION ALL
    SELECT 'Simple Habits',
           'Good habits grow slowly when you practice every single day. Keep your eyes on the screen, let your fingers rest lightly on the home row, and focus on steady rhythm rather than rushing.' ,
           'EASY'
    UNION ALL
    SELECT 'A Walk in the Park',
           'Walking along the stone path after rain brings cool air and fresh scents. Children laugh near the wooden bridge as small boats drift gently across the clear pond.',
           'EASY'
    UNION ALL
    SELECT 'Object-Oriented Design',
           'Object-oriented programming organizes software around reusable classes and objects rather than isolated functions. Encapsulation protects internal state, inheritance shares common behavior, and polymorphism lets different implementations respond cleanly through a shared interface.',
           'MEDIUM'
    UNION ALL
    SELECT 'Database Reliability',
           'Relational databases preserve data integrity through primary keys, foreign keys, and well-structured transactions. Using prepared statements in JDBC prevents SQL injection vulnerabilities while keeping queries both predictable and maintainable.',
           'MEDIUM'
    UNION ALL
    SELECT 'Deliberate Practice',
           'Consistent typing speed develops from muscle memory, posture, and visual focus ahead of the cursor. Instead of glancing down at the keyboard after every error, pause briefly, recognize the finger placement, and maintain an even cadence across punctuation marks.',
           'MEDIUM'
    UNION ALL
    SELECT 'Concurrency and Timing',
           'Accurate performance benchmarks rely on monotonic clocks such as System.nanoTime() rather than wall-clock timestamps, because scheduler jitter, garbage collection pauses, or operating system clock adjustments can skew naive countdown loops in interactive desktop software.',
           'HARD'
    UNION ALL
    SELECT 'Algorithms and Complexity',
           'Evaluating algorithm efficiency requires analyzing both worst-case time complexity O(n log n) and auxiliary space trade-offs. Balanced search trees, hash tables with low load factors, and cache-friendly arrays each excel under distinct workload constraints.',
           'HARD'
    UNION ALL
    SELECT 'Clean Architecture',
           'Decoupling presentation controllers from domain services and persistence gateways enables independent unit testing without spinning up a graphical runtime or live database server. Clear boundaries reduce regression risk whenever requirements evolve.',
           'HARD'
) AS seed_data
WHERE NOT EXISTS (SELECT 1 FROM passages LIMIT 1);
