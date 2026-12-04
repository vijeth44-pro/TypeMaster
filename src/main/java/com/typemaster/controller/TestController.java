package com.typemaster.controller;

import com.typemaster.exception.PassageNotFoundException;
import com.typemaster.model.TestResult;
import com.typemaster.model.TypingPassage;
import com.typemaster.service.PassageService;
import com.typemaster.service.ResultCalculator;
import com.typemaster.service.ResultService;
import com.typemaster.service.TestSession;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Controller for the live timed typing test screen.
 */
public class TestController {

    private static final Color COLOR_CORRECT = Color.web("#16a34a");
    private static final Color COLOR_INCORRECT = Color.web("#dc2626");
    private static final Color COLOR_CURRENT = Color.web("#4f46e5");
    private static final Color COLOR_UNTYPED = Color.web("#64748b");
    private static final Font PASSAGE_FONT = Font.font("Consolas", 18);
    private static final Font CURRENT_CHAR_FONT = Font.font("Consolas", FontWeight.BOLD, 18);

    @FXML private Label passageMetaLabel;
    @FXML private Label passageTitleLabel;
    @FXML private Label promptStatusLabel;
    @FXML private Label timerLabel;
    @FXML private Label liveWpmLabel;
    @FXML private Label liveAccuracyLabel;
    @FXML private Label liveErrorsLabel;
    @FXML private Label progressLabel;
    @FXML private TextFlow passageTextFlow;
    @FXML private TextArea typingInputArea;

    private final PassageService passageService = new PassageService();
    private final ResultService resultService = new ResultService();

    private TestSession session;
    private AnimationTimer uiTimer;
    private boolean sessionFinished = false;

    @FXML
    public void initialize() {
        setupSession(SessionContext.getInstance().getActivePassage());

        typingInputArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (sessionFinished || session == null) {
                return;
            }
            String expected = session.getPassage().getPassageText();
            if (newVal != null && newVal.length() > expected.length()) {
                String trimmed = newVal.substring(0, expected.length());
                typingInputArea.setText(trimmed);
                return;
            }
            ResultCalculator.TypingMetrics metrics = session.updateTypedText(newVal);
            renderPassageHighlight(newVal == null ? "" : newVal);
            updateTelemetry(metrics);

            if (session.getTimerManager().hasStarted()) {
                promptStatusLabel.setText("Typing in progress — keep your eyes on the passage!");
            }

            if (session.isCompleted()) {
                finishSession();
            }
        });

        startUiTimer();
        Platform.runLater(() -> typingInputArea.requestFocus());
    }

    private void setupSession(TypingPassage passage) {
        SessionContext ctx = SessionContext.getInstance();
        TypingPassage chosen = passage;
        if (chosen == null) {
            try {
                chosen = passageService.getRandomPassage(ctx.getSelectedDifficulty());
            } catch (PassageNotFoundException e) {
                chosen = new TypingPassage(0, "Default Passage",
                        "Practice typing steadily with calm focus and accurate keystrokes.", ctx.getSelectedDifficulty());
            }
            ctx.setActivePassage(chosen);
        }

        sessionFinished = false;
        session = new TestSession(
                ctx.getCurrentUser(),
                chosen,
                ctx.getSelectedDurationSeconds(),
                ctx.getSelectedScoringStrategy()
        );

        passageTitleLabel.setText(chosen.getTitle());
        passageMetaLabel.setText(chosen.getDifficulty().getDisplayName()
                + " · " + ctx.getSelectedDurationSeconds() + "s · "
                + ctx.getSelectedScoringStrategy().getName());
        promptStatusLabel.setText("Start typing below — timer begins on your first keystroke.");

        typingInputArea.setDisable(false);
        typingInputArea.clear();
        timerLabel.setText(session.getTimerManager().formatRemaining(ctx.getSelectedDurationSeconds()));
        liveWpmLabel.setText("0.0");
        liveAccuracyLabel.setText("100.0%");
        liveErrorsLabel.setText("0");
        renderPassageHighlight("");
    }

    private void startUiTimer() {
        stopUiTimer();
        uiTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (session == null || sessionFinished) {
                    return;
                }
                int duration = session.getDurationSeconds();
                timerLabel.setText(session.getTimerManager().formatRemaining(duration));
                if (session.getTimerManager().hasStarted()) {
                    updateTelemetry(session.getCurrentMetrics());
                }
                if (session.getTimerManager().isTimeUp(duration)) {
                    finishSession();
                }
            }
        };
        uiTimer.start();
    }

    private void stopUiTimer() {
        if (uiTimer != null) {
            uiTimer.stop();
            uiTimer = null;
        }
    }

    private void renderPassageHighlight(String typed) {
        String expected = session.getPassage().getPassageText();
        passageTextFlow.getChildren().clear();

        int len = expected.length();
        int typedLen = typed.length();
        for (int i = 0; i < len; i++) {
            char ch = expected.charAt(i);
            Text token = new Text(String.valueOf(ch));
            if (i < typedLen) {
                if (typed.charAt(i) == ch) {
                    token.setFill(COLOR_CORRECT);
                    token.setFont(PASSAGE_FONT);
                } else {
                    token.setFill(COLOR_INCORRECT);
                    token.setUnderline(true);
                    token.setFont(CURRENT_CHAR_FONT);
                }
            } else if (i == typedLen) {
                token.setFill(COLOR_CURRENT);
                token.setUnderline(true);
                token.setFont(CURRENT_CHAR_FONT);
            } else {
                token.setFill(COLOR_UNTYPED);
                token.setFont(PASSAGE_FONT);
            }
            passageTextFlow.getChildren().add(token);
        }

        progressLabel.setText(typedLen + " / " + len + " characters");
    }

    private void updateTelemetry(ResultCalculator.TypingMetrics metrics) {
        liveWpmLabel.setText(String.format("%.1f", metrics.getNetWpm()));
        liveAccuracyLabel.setText(String.format("%.1f%%", metrics.getAccuracy()));
        liveErrorsLabel.setText(String.valueOf(Math.max(metrics.getIncorrectChars(), session.getMistakeEvents())));
    }

    private void finishSession() {
        if (sessionFinished || session == null) {
            return;
        }
        sessionFinished = true;
        stopUiTimer();
        typingInputArea.setDisable(true);

        SessionContext ctx = SessionContext.getInstance();
        TestResult rawResult = session.completeSession();
        TestResult savedResult = resultService.recordResult(ctx.getCurrentUser(), rawResult, ctx.getSessionHistory());
        ctx.addSessionResult(savedResult);
        ctx.setLastResult(savedResult);

        SceneNavigator.navigateTo("/fxml/result.fxml");
    }

    @FXML
    private void handleRestart() {
        setupSession(session.getPassage());
        startUiTimer();
        Platform.runLater(() -> typingInputArea.requestFocus());
    }

    @FXML
    private void handleNewPassage() {
        SessionContext ctx = SessionContext.getInstance();
        try {
            TypingPassage next = passageService.getRandomPassage(ctx.getSelectedDifficulty());
            ctx.setActivePassage(next);
            setupSession(next);
            startUiTimer();
            Platform.runLater(() -> typingInputArea.requestFocus());
        } catch (PassageNotFoundException e) {
            promptStatusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleFinishEarly() {
        if (session != null && session.getTimerManager().hasStarted()) {
            finishSession();
        } else {
            handleBackHome();
        }
    }

    @FXML
    private void handleBackHome() {
        stopUiTimer();
        SceneNavigator.navigateTo("/fxml/home.fxml");
    }
}
