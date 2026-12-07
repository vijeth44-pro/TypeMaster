package com.typemaster.controller;

import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import com.typemaster.model.UserStats;
import com.typemaster.service.PassageService;
import com.typemaster.service.ResultService;
import com.typemaster.service.ScoringStrategy;
import com.typemaster.service.StandardScoringStrategy;
import com.typemaster.service.StrictAccuracyScoringStrategy;
import com.typemaster.util.AppConstants;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

/**
 * Controller for the Home dashboard: stats overview and test configuration.
 */
public class HomeController {

    @FXML private Label userBadgeLabel;
    @FXML private Button managePassagesButton;
    @FXML private Label welcomeLabel;

    @FXML private Label bestWpmLabel;
    @FXML private Label bestAccuracyLabel;
    @FXML private Label avgWpmLabel;
    @FXML private Label testsCompletedLabel;

    @FXML private ToggleButton dur30Btn;
    @FXML private ToggleButton dur60Btn;
    @FXML private ToggleButton dur120Btn;

    @FXML private ToggleButton diffEasyBtn;
    @FXML private ToggleButton diffMediumBtn;
    @FXML private ToggleButton diffHardBtn;

    @FXML private ComboBox<ScoringStrategy> scoringStrategyCombo;
    @FXML private Label statusLabel;

    private final ToggleGroup durationGroup = new ToggleGroup();
    private final ToggleGroup difficultyGroup = new ToggleGroup();
    private final ResultService resultService = new ResultService();
    private final PassageService passageService = new PassageService();

    @FXML
    public void initialize() {
        SessionContext ctx = SessionContext.getInstance();
        User currentUser = ctx.getCurrentUser();

        // Polymorphic dashboard message from User subclass (Student, Admin, or GuestUser)
        welcomeLabel.setText(currentUser.showDashboard());
        userBadgeLabel.setText(currentUser.getUsername() + " · " + currentUser.getRole().getDisplayName());

        boolean isAdmin = currentUser.canManagePassages();
        managePassagesButton.setVisible(isAdmin);
        managePassagesButton.setManaged(isAdmin);

        setupToggleGroups(ctx);
        setupScoringStrategies(ctx);
        loadUserStats(ctx, currentUser);
    }

    private void setupToggleGroups(SessionContext ctx) {
        dur30Btn.setToggleGroup(durationGroup);
        dur60Btn.setToggleGroup(durationGroup);
        dur120Btn.setToggleGroup(durationGroup);

        dur30Btn.setUserData(AppConstants.DURATION_30_SEC);
        dur60Btn.setUserData(AppConstants.DURATION_1_MIN);
        dur120Btn.setUserData(AppConstants.DURATION_2_MIN);

        int dur = ctx.getSelectedDurationSeconds();
        if (dur == AppConstants.DURATION_30_SEC) {
            dur30Btn.setSelected(true);
        } else if (dur == AppConstants.DURATION_2_MIN) {
            dur120Btn.setSelected(true);
        } else {
            dur60Btn.setSelected(true);
        }

        diffEasyBtn.setToggleGroup(difficultyGroup);
        diffMediumBtn.setToggleGroup(difficultyGroup);
        diffHardBtn.setToggleGroup(difficultyGroup);

        diffEasyBtn.setUserData(Difficulty.EASY);
        diffMediumBtn.setUserData(Difficulty.MEDIUM);
        diffHardBtn.setUserData(Difficulty.HARD);

        Difficulty diff = ctx.getSelectedDifficulty();
        if (diff == Difficulty.EASY) {
            diffEasyBtn.setSelected(true);
        } else if (diff == Difficulty.HARD) {
            diffHardBtn.setSelected(true);
        } else {
            diffMediumBtn.setSelected(true);
        }

        // Prevent deselecting all options in a ToggleGroup
        durationGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
            }
        });
        difficultyGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
            }
        });
    }

    private void setupScoringStrategies(SessionContext ctx) {
        StandardScoringStrategy standard = new StandardScoringStrategy();
        StrictAccuracyScoringStrategy strict = new StrictAccuracyScoringStrategy();
        scoringStrategyCombo.setItems(FXCollections.observableArrayList(standard, strict));

        if (ctx.getSelectedScoringStrategy() instanceof StrictAccuracyScoringStrategy) {
            scoringStrategyCombo.getSelectionModel().select(strict);
        } else {
            scoringStrategyCombo.getSelectionModel().select(standard);
        }
    }

    private void loadUserStats(SessionContext ctx, User user) {
        UserStats stats = resultService.getUserStats(user, ctx.getSessionHistory());
        bestWpmLabel.setText(String.format("%.1f WPM", stats.getBestWpm()));
        bestAccuracyLabel.setText(String.format("%.1f%%", stats.getBestAccuracy()));
        avgWpmLabel.setText(String.format("%.1f WPM", stats.getAverageWpm()));
        testsCompletedLabel.setText(String.valueOf(stats.getTestsCompleted()));
    }

    @FXML
    private void handleStartTest() {
        SessionContext ctx = SessionContext.getInstance();
        int duration = durationGroup.getSelectedToggle() != null
                ? (Integer) durationGroup.getSelectedToggle().getUserData()
                : AppConstants.DURATION_1_MIN;
        Difficulty difficulty = difficultyGroup.getSelectedToggle() != null
                ? (Difficulty) difficultyGroup.getSelectedToggle().getUserData()
                : Difficulty.MEDIUM;
        ScoringStrategy strategy = scoringStrategyCombo.getValue() != null
                ? scoringStrategyCombo.getValue()
                : new StandardScoringStrategy();

        ctx.setSelectedDurationSeconds(duration);
        ctx.setSelectedDifficulty(difficulty);
        ctx.setSelectedScoringStrategy(strategy);

        try {
            TypingPassage passage = passageService.getRandomPassage(difficulty);
            ctx.setActivePassage(passage);
            SceneNavigator.navigateTo("/fxml/test.fxml");
        } catch (PassageNotFoundException e) {
            statusLabel.setText(e.getMessage());
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
        }
    }

    @FXML
    private void handleOpenHistory() {
        SceneNavigator.navigateTo("/fxml/history.fxml");
    }

    @FXML
    private void handleOpenAdminPassages() {
        SceneNavigator.navigateTo("/fxml/admin_passages.fxml");
    }

    @FXML
    private void handleLogout() {
        SessionContext.getInstance().resetForUser(null);
        SceneNavigator.navigateTo("/fxml/login.fxml");
    }
}
