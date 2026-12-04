package com.typemaster.controller;

import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.service.PassageService;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for displaying final test results and navigation options.
 */
public class ResultController {

    @FXML private Label passageSummaryLabel;
    @FXML private Label personalBestBadge;
    @FXML private Label netWpmLabel;
    @FXML private Label accuracyLabel;
    @FXML private Label errorCountLabel;
    @FXML private Label timeTakenLabel;
    @FXML private Label grossWpmLabel;
    @FXML private Label correctCharsLabel;
    @FXML private Label incorrectCharsLabel;
    @FXML private Label totalCharsLabel;
    @FXML private Label persistenceLabel;

    private final PassageService passageService = new PassageService();

    @FXML
    public void initialize() {
        TestResult result = SessionContext.getInstance().getLastResult();
        if (result == null) {
            SceneNavigator.navigateTo("/fxml/home.fxml");
            return;
        }

        passageSummaryLabel.setText(
                (result.getPassageTitle() == null ? "Passage" : result.getPassageTitle())
                        + " · " + result.getDifficultyLabel()
                        + " · " + (result.getScoringMode() == null ? "Standard" : result.getScoringMode())
        );

        boolean isBest = result.isPersonalBest();
        personalBestBadge.setVisible(isBest);
        personalBestBadge.setManaged(isBest);

        netWpmLabel.setText(String.format("%.1f", result.getWpm()));
        accuracyLabel.setText(String.format("%.1f%%", result.getAccuracy()));
        errorCountLabel.setText(String.valueOf(result.getErrorCount()));
        timeTakenLabel.setText(result.getFormattedElapsedTime());

        grossWpmLabel.setText(String.format("%.1f WPM", result.getGrossWpm()));
        correctCharsLabel.setText(String.valueOf(result.getCorrectChars()));
        incorrectCharsLabel.setText(String.valueOf(result.getIncorrectChars()));
        totalCharsLabel.setText(String.valueOf(result.getTotalChars()));

        if (result.isPersisted()) {
            persistenceLabel.setText("Saved to MySQL database (Result ID #" + result.getResultId() + ").");
        } else if (SessionContext.getInstance().getCurrentUser().isGuest()) {
            persistenceLabel.setText("Guest mode: kept in current session history only (sign in to persist to MySQL).");
        } else {
            persistenceLabel.setText("MySQL offline: result kept in current session memory.");
        }
    }

    @FXML
    private void handleRetrySame() {
        SceneNavigator.navigateTo("/fxml/test.fxml");
    }

    @FXML
    private void handleNewPassage() {
        SessionContext ctx = SessionContext.getInstance();
        try {
            TypingPassage next = passageService.getRandomPassage(ctx.getSelectedDifficulty());
            ctx.setActivePassage(next);
        } catch (PassageNotFoundException ignored) {
            // Keep existing passage
        }
        SceneNavigator.navigateTo("/fxml/test.fxml");
    }

    @FXML
    private void handleViewHistory() {
        SceneNavigator.navigateTo("/fxml/history.fxml");
    }

    @FXML
    private void handleBackHome() {
        SceneNavigator.navigateTo("/fxml/home.fxml");
    }
}
