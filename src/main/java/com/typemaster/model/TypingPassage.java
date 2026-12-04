package com.typemaster.model;

import java.time.LocalDateTime;

/**
 * Represents a typing passage with difficulty metadata.
 */
public class TypingPassage {

    private int passageId;
    private String title;
    private String passageText;
    private Difficulty difficulty;
    private Integer createdBy;
    private LocalDateTime createdAt;

    public TypingPassage() {
        this.difficulty = Difficulty.MEDIUM;
        this.createdAt = LocalDateTime.now();
    }

    public TypingPassage(int passageId, String title, String passageText, Difficulty difficulty) {
        this.passageId = passageId;
        this.title = title;
        this.passageText = passageText;
        this.difficulty = difficulty == null ? Difficulty.MEDIUM : difficulty;
        this.createdAt = LocalDateTime.now();
    }

    public int getCharCount() {
        return passageText == null ? 0 : passageText.length();
    }

    public int getWordCount() {
        if (passageText == null || passageText.trim().isEmpty()) {
            return 0;
        }
        return passageText.trim().split("\\s+").length;
    }

    public int getPassageId() {
        return passageId;
    }

    public void setPassageId(int passageId) {
        this.passageId = passageId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPassageText() {
        return passageText;
    }

    public void setPassageText(String passageText) {
        this.passageText = passageText;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "[" + difficulty.getDisplayName() + "] " + title;
    }
}
