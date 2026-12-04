# Project Synopsis: TypeMaster

**Project Title:** TypeMaster – Java-Based Typing Speed Test and Performance Tracker  
**Category:** Java OOP Mini Project (Desktop Application)  
**Technology Stack:** Java 21, JavaFX 23, MySQL 8, JDBC, Maven, JUnit 5  

---

## 1. Problem Statement
Many learners and students preparing for competitive or typing skill exams want to improve their typing speed and accuracy, yet lack a clean, offline-capable desktop tool that measures real-time performance, highlights character-level mistakes immediately, and tracks historical improvement securely.

## 2. Project Objectives
1. Measure typing speed accurately in Gross WPM and Net WPM using monotonic nanosecond timing.
2. Calculate typing accuracy percentage and track character-level errors.
3. Support multiple test durations (`30 sec`, `1 min`, `2 min`) and difficulty levels (`Easy`, `Medium`, `Hard`).
4. Provide user registration and authentication with salted password hashing (`PBKDF2WithHmacSHA256`), plus a Guest Mode for instant practice.
5. Persist user accounts, passages, and test results in MySQL using JDBC (`PreparedStatement`), while failing gracefully into offline/guest mode if MySQL is unavailable.
6. Demonstrate core Java Object-Oriented Programming concepts cleanly across modular packages.

## 3. Functional Requirements
| ID | Requirement | Implemented Module |
|---|---|---|
| FR1 | Register and authenticate users (plus Guest Mode) | `AuthService`, `UserDAO`, `LoginController` |
| FR2 | Select test duration, difficulty, and scoring mode | `HomeController`, `SessionContext` |
| FR3 | Display passage with live per-character feedback and accept input | `TestController`, `TextFlow` |
| FR4 | Start timer on first keystroke, update live, stop on completion or timeout | `TimerManager`, `TestSession` |
| FR5 | Calculate Net WPM, Gross WPM, Accuracy %, and Error Count | `ResultCalculator`, `ScoringStrategy` |
| FR6 | Display detailed test result summary and personal best badge | `ResultController` |
| FR7 | Persist results and passages in MySQL via JDBC | `DatabaseManager`, `ResultDAO`, `PassageDAO` |
| FR8 | Display personal history, summary statistics, and leaderboard | `HistoryController`, `ResultService` |

## 4. Non-Functional Requirements
- **Performance:** Uses monotonic `System.nanoTime()` in `TimerManager` and `AnimationTimer` in JavaFX so UI frame drops never skew WPM or countdown accuracy.
- **Security:** Passwords are salted and hashed via `PBKDF2WithHmacSHA256` in `PasswordHasher` and verified in constant time (`MessageDigest.isEqual`). All JDBC queries use `PreparedStatement`.
- **Reliability:** Graceful offline fallback (`PassageService` falls back to bundled `passages/passages.txt`, `ResultService` falls back to session memory) ensures database downtime never crashes the application.
- **Maintainability:** Layered MVC + Service + DAO architecture (`model`, `controller`, `service`, `dao`, `util`, `exception`).

## 5. Java OOP Concepts Mapping (Viva Reference)
| OOP Concept | Where Implemented |
|---|---|
| **Classes & Objects** | `User`, `Student`, `Admin`, `GuestUser`, `TypingPassage`, `TestResult`, `TestSession`, `TypingTest` |
| **Encapsulation** | Private fields with getters/setters across all `model` classes and immutable `TypingMetrics` / `UserStats` |
| **Inheritance** | `Student`, `Admin`, and `GuestUser` extend abstract `User`; `StandardScoringStrategy` & `StrictAccuracyScoringStrategy` extend `AbstractScoringStrategy`; custom exceptions extend `TypeMasterException` |
| **Abstraction** | Abstract classes `User` and `AbstractScoringStrategy`; interfaces `ScoringStrategy`, `Repository<T, ID>`, `ResultRepository` |
| **Method Overloading** | Multiple constructors and `startSession(...)` overloads in `TypingTest` |
| **Method Overriding** | `showDashboard()` and `canManagePassages()` overridden in `Student`, `Admin`, and `GuestUser`; `calculateNetWpm(...)` overridden in scoring strategies |
| **Polymorphism** | `User` reference holding `Student`/`Admin`/`GuestUser` in `SessionContext` & `HomeController`; `ScoringStrategy` selected dynamically at runtime |
| **Static & Final** | `AppConstants` (`public static final` constants), `PasswordHasher`, `InputValidator`, `SceneNavigator` |
| **Exception Handling** | Custom checked exception hierarchy: `TypeMasterException`, `DatabaseException`, `AuthenticationException`, `ValidationException`, `PassageNotFoundException` |
| **Collections & Generics** | `List<TypingPassage>`, `EnumMap<Difficulty, List<TypingPassage>>`, `List<TestResult>`, `List<LeaderboardEntry>`, generic `Repository<T, ID>` |

## 6. Typing Calculations
- **Gross WPM:** $\frac{\text{Total Typed Characters}}{5 \times \text{Elapsed Minutes}}$
- **Standard Net WPM:** $\frac{\text{Correct Characters}}{5 \times \text{Elapsed Minutes}}$
- **Strict Accuracy Net WPM:** $\frac{\max(0, \text{Correct Characters} - \text{Incorrect Characters})}{5 \times \text{Elapsed Minutes}}$
- **Accuracy (%):** $\frac{\text{Correct Characters}}{\text{Total Typed Characters}} \times 100$
