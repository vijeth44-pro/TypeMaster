# TypeMaster Architecture & UML Diagrams

## 1. Use-Case Diagram
```mermaid
flowchart LR
    User["Student / Registered User"]
    Guest["Guest User"]
    Admin["Admin User"]

    UC1(["Register Account"])
    UC2(["Login"])
    UC3(["Continue as Guest"])
    UC4(["Select Duration & Difficulty"])
    UC5(["Take Timed Typing Test"])
    UC6(["View Final Result"])
    UC7(["View Personal History & Stats"])
    UC8(["View Global Leaderboard"])
    UC9(["Add / Delete Passages"])

    User --> UC1
    User --> UC2
    User --> UC4
    User --> UC5
    User --> UC6
    User --> UC7
    User --> UC8

    Guest --> UC3
    Guest --> UC4
    Guest --> UC5
    Guest --> UC6

    Admin --> UC2
    Admin --> UC4
    Admin --> UC5
    Admin --> UC9
```

---

## 2. Class Diagram
```mermaid
classDiagram
    class User {
        <<abstract>>
        -int userId
        -String username
        -String email
        -String passwordHash
        -UserRole role
        +showDashboard()* String
        +canManagePassages()* boolean
        +isGuest() boolean
    }
    class Student {
        +showDashboard() String
        +canManagePassages() boolean
    }
    class Admin {
        +showDashboard() String
        +canManagePassages() boolean
    }
    class GuestUser {
        +showDashboard() String
        +canManagePassages() boolean
    }
    User <|-- Student
    User <|-- Admin
    User <|-- GuestUser

    class ScoringStrategy {
        <<interface>>
        +getName() String
        +calculateNetWpm(correct, incorrect, total, mins) double
        +calculateGrossWpm(total, mins) double
        +calculateAccuracy(correct, total) double
    }
    class AbstractScoringStrategy {
        <<abstract>>
        +calculateGrossWpm(total, mins) double
        +calculateAccuracy(correct, total) double
    }
    class StandardScoringStrategy {
        +calculateNetWpm(...) double
    }
    class StrictAccuracyScoringStrategy {
        +calculateNetWpm(...) double
    }
    ScoringStrategy <|.. AbstractScoringStrategy
    AbstractScoringStrategy <|-- StandardScoringStrategy
    AbstractScoringStrategy <|-- StrictAccuracyScoringStrategy

    class TypingTest {
        -Map~Difficulty, List~TypingPassage~~ passagesByDifficulty
        +startSession(User, Difficulty) TestSession
        +startSession(User, Difficulty, int) TestSession
        +startSession(User, Difficulty, int, ScoringStrategy) TestSession
    }
    class TestSession {
        -User user
        -TypingPassage passage
        -TimerManager timerManager
        -ResultCalculator resultCalculator
        +updateTypedText(String) TypingMetrics
        +completeSession() TestResult
    }
    class TimerManager {
        +start()
        +stop()
        +getElapsedSeconds() double
        +isTimeUp(int) boolean
    }
    class ResultCalculator {
        -ScoringStrategy scoringStrategy
        +evaluate(expected, typed, mins) TypingMetrics
        +buildResult(...) TestResult
    }
    TypingTest --> TestSession : creates
    TestSession *-- TimerManager
    TestSession *-- ResultCalculator
    ResultCalculator --> ScoringStrategy

    class Repository~T, ID~ {
        <<interface>>
        +save(T) T
        +findById(ID) Optional~T~
        +findAll() List~T~
        +deleteById(ID) boolean
    }
    class ResultRepository {
        <<interface>>
        +findByUserId(int) List~TestResult~
        +findUserStats(int) UserStats
        +findLeaderboard(int) List~LeaderboardEntry~
    }
    class UserDAO
    class PassageDAO
    class ResultDAO
    Repository <|-- ResultRepository
    Repository <|.. UserDAO
    Repository <|.. PassageDAO
    ResultRepository <|.. ResultDAO
```

---

## 3. Database Entity-Relationship (ER) Diagram
```mermaid
erDiagram
    USERS ||--o{ TEST_RESULTS : "completes"
    PASSAGES ||--o{ TEST_RESULTS : "used in"
    USERS ||--o{ PASSAGES : "authors (optional)"

    USERS {
        int user_id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        enum role
        timestamp created_at
    }

    PASSAGES {
        int passage_id PK
        varchar title
        text passage_text
        enum difficulty
        int created_by FK
        timestamp created_at
    }

    TEST_RESULTS {
        int result_id PK
        int user_id FK
        int passage_id FK
        int duration_seconds
        double wpm
        double gross_wpm
        double accuracy
        int correct_chars
        int incorrect_chars
        int total_chars
        int error_count
        timestamp test_date
    }
```

---

## 4. Verification Test Cases
| TC ID | Scenario | Expected Outcome | Verification |
|---|---|---|---|
| TC-01 | Start 30-second test & begin typing | Timer starts on first keystroke and counts down accurately | Verified in `TypingTestAndSessionTest` & `TestController` |
| TC-02 | Type 250 chars (240 correct) in 1 minute | Net WPM = 48.0, Gross WPM = 50.0, Accuracy = 96.0% | Verified in `ResultCalculatorTest` |
| TC-03 | Type mistakes and backspace | Mistake events counted; live character colors update | Verified in `TypingTestAndSessionTest` & `TestController` |
| TC-04 | Complete passage before timer ends | Test finishes immediately and displays Result screen | Verified in `TypingTestAndSessionTest` |
| TC-05 | Invalid login/registration input | Validation/Authentication error displayed without crash | Verified in `SecurityAndValidationTest` & `LoginController` |
| TC-06 | Password security | Stored as salted `PBKDF2WithHmacSHA256`, never plain text | Verified in `SecurityAndValidationTest` |
| TC-07 | MySQL unavailable / offline mode | App stays responsive in Guest Mode using bundled passages | Verified in `DatabaseManager` & `PassageService` |
