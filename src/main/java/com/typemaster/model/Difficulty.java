package com.typemaster.model;

/**
 * Difficulty levels for typing passages.
 */
public enum Difficulty {
    EASY("Easy", "Easy everyday sentences with simple punctuation"),
    MEDIUM("Medium", "Balanced paragraphs with technical and general vocabulary"),
    HARD("Hard", "Dense passages with complex punctuation, symbols, and terminology");

    private final String displayName;
    private final String description;

    Difficulty(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public static Difficulty fromString(String value) {
        if (value == null) {
            return MEDIUM;
        }
        for (Difficulty difficulty : values()) {
            if (difficulty.name().equalsIgnoreCase(value.trim())
                    || difficulty.displayName.equalsIgnoreCase(value.trim())) {
                return difficulty;
            }
        }
        return MEDIUM;
    }
}
