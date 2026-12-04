# TypeMaster — Typing Speed Test & Performance Tracker

**TypeMaster** is a Java OOP desktop application built with **JavaFX**, **MySQL**, **JDBC**, and **Maven**. It measures typing speed (Gross & Net WPM), accuracy percentage, and character errors in real time, and persists user performance history in MySQL.

## Features
- **User Registration, Login & Guest Mode**: Salted `PBKDF2WithHmacSHA256` password hashing (`PasswordHasher`), role support (`Student` and `Admin`), and instant Guest Mode.
- **Timed Typing Tests**: Configurable durations (`30 sec`, `1 min`, `2 min`), difficulty levels (`Easy`, `Medium`, `Hard`), and scoring strategies (`Standard Net WPM` and `Strict Accuracy`).
- **Real-Time Visual Feedback**: Character-by-character green/red/cursor highlighting via JavaFX `TextFlow` and monotonic nanosecond timing (`System.nanoTime()`).
- **Performance History & Leaderboard**: Personal best tracking, average WPM, full attempt history, and global leaderboard backed by MySQL.
- **Admin Passage Manager**: Admin users can add and delete custom typing passages.
- **Graceful Offline Fallback**: Automatically falls back to bundled passages (`src/main/resources/passages/passages.txt`) and in-memory session history if MySQL is not running.

## Project Structure
```text
TypeMaster/
├── pom.xml
├── database/
│   └── schema.sql
├── docs/
│   ├── PROJECT_SYNOPSIS.md
│   └── DIAGRAMS.md
└── src/
    ├── main/
    │   ├── java/com/typemaster/
    │   │   ├── Main.java
    │   │   ├── controller/   # JavaFX controllers (Login, Home, Test, Result, History, Admin)
    │   │   ├── dao/          # JDBC DAOs & generic Repository<T, ID>
    │   │   ├── exception/    # Custom domain & infrastructure exceptions
    │   │   ├── model/        # User hierarchy (Student, Admin, GuestUser), Passage, TestResult
    │   │   ├── service/      # Core typing engine, TimerManager, ScoringStrategy, Services
    │   │   └── util/         # AppConstants, PasswordHasher, InputValidator, SessionContext
    │   └── resources/
    │       ├── fxml/         # JavaFX FXML views
    │       ├── css/          # Modern stylesheet
    │       ├── passages/     # Offline fallback passages
    │       └── db.properties # MySQL connection settings
    └── test/
        └── java/com/typemaster/ # JUnit 5 unit tests
```

## Setup & Run

### 1. MySQL Setup (Optional for Guest Mode, Required for Persistent Accounts)
Run `database/schema.sql` in MySQL, or simply start MySQL and update `src/main/resources/db.properties` (or set `TYPEMASTER_DB_URL`, `TYPEMASTER_DB_USER`, `TYPEMASTER_DB_PASSWORD`). On startup, `DatabaseManager` also automatically creates the `typemaster` database, tables, and seed passages if MySQL is reachable.

### 2. Run Unit Tests
```bash
mvn test
```

### 3. Launch the JavaFX Desktop Application
```bash
mvn javafx:run
```
