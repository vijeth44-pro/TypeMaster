package com.typemaster.service;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.dao.PassageDAO;
import com.typemaster.exception.DatabaseException;
import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.exception.ValidationException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import com.typemaster.util.InputValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Provides typing passages from MySQL with automatic fallback to bundled resource passages.
 */
public class PassageService {

    private final PassageDAO passageDAO;
    private final DatabaseManager dbManager;
    private final Random random = new Random();

    public PassageService() {
        this(new PassageDAO(), DatabaseManager.getInstance());
    }

    public PassageService(PassageDAO passageDAO, DatabaseManager dbManager) {
        this.passageDAO = passageDAO;
        this.dbManager = dbManager;
    }

    public List<TypingPassage> getAllPassages() {
        if (dbManager.isAvailable()) {
            try {
                List<TypingPassage> dbPassages = passageDAO.findAll();
                if (!dbPassages.isEmpty()) {
                    return dbPassages;
                }
            } catch (DatabaseException ignored) {
                // Fall back to local resource passages
            }
        }
        return loadBundledPassages();
    }

    public List<TypingPassage> getPassagesByDifficulty(Difficulty difficulty) {
        Difficulty target = difficulty == null ? Difficulty.MEDIUM : difficulty;
        if (dbManager.isAvailable()) {
            try {
                List<TypingPassage> dbPassages = passageDAO.findByDifficulty(target);
                if (!dbPassages.isEmpty()) {
                    return dbPassages;
                }
            } catch (DatabaseException ignored) {
                // Fall back to local resource passages
            }
        }
        List<TypingPassage> filtered = new ArrayList<>();
        for (TypingPassage passage : loadBundledPassages()) {
            if (passage.getDifficulty() == target) {
                filtered.add(passage);
            }
        }
        return filtered;
    }

    public TypingPassage getRandomPassage(Difficulty difficulty) throws PassageNotFoundException {
        List<TypingPassage> candidates = getPassagesByDifficulty(difficulty);
        if (candidates.isEmpty()) {
            throw new PassageNotFoundException("No passages found for difficulty: " + difficulty);
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    public TypingPassage addPassage(String title, String text, Difficulty difficulty, User author)
            throws ValidationException, DatabaseException {
        if (author == null || !author.canManagePassages()) {
            throw new ValidationException("Only Admin users can add passages.");
        }
        InputValidator.validatePassage(title, text);

        TypingPassage passage = new TypingPassage();
        passage.setTitle(title.trim());
        passage.setPassageText(text.trim().replaceAll("\\s+", " "));
        passage.setDifficulty(difficulty == null ? Difficulty.MEDIUM : difficulty);
        passage.setCreatedBy(author.getUserId() > 0 ? author.getUserId() : null);

        return passageDAO.save(passage);
    }

    public boolean deletePassage(int passageId, User actor) throws ValidationException, DatabaseException {
        if (actor == null || !actor.canManagePassages()) {
            throw new ValidationException("Only Admin users can delete passages.");
        }
        return passageDAO.deleteById(passageId);
    }

    public List<TypingPassage> loadBundledPassages() {
        List<TypingPassage> passages = new ArrayList<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("passages/passages.txt")) {
            if (is == null) {
                return defaultEmergencyPassages();
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                int idCounter = 1;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    String[] parts = trimmed.split("\\|", 3);
                    if (parts.length == 3) {
                        Difficulty diff = Difficulty.fromString(parts[0]);
                        String title = parts[1].trim();
                        String text = parts[2].trim();
                        passages.add(new TypingPassage(idCounter++, title, text, diff));
                    }
                }
            }
        } catch (IOException ignored) {
            return defaultEmergencyPassages();
        }
        return passages.isEmpty() ? defaultEmergencyPassages() : passages;
    }

    private List<TypingPassage> defaultEmergencyPassages() {
        return List.of(
                new TypingPassage(1, "Quick Practice",
                        "Practice typing steadily with calm focus and accurate keystrokes every day.", Difficulty.EASY),
                new TypingPassage(2, "OOP Principles",
                        "Encapsulation, inheritance, abstraction, and polymorphism form the four pillars of object-oriented design.", Difficulty.MEDIUM),
                new TypingPassage(3, "Precision Engineering",
                        "High-precision desktop applications decouple domain models from storage layers and measure time monotonically.", Difficulty.HARD)
        );
    }
}
