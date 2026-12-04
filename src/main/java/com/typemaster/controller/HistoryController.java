package com.typemaster.controller;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.model.LeaderboardEntry;
import com.typemaster.model.TestResult;
import com.typemaster.model.User;
import com.typemaster.model.UserStats;
import com.typemaster.service.ResultService;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Controller for displaying personal typing test history and global leaderboard.
 */
public class HistoryController {

    @FXML private Label bestWpmLabel;
    @FXML private Label bestAccLabel;
    @FXML private Label avgWpmLabel;
    @FXML private Label totalTestsLabel;
    @FXML private Label historyNoticeLabel;

    @FXML private TableView<TestResult> historyTable;
    @FXML private TableColumn<TestResult, String> colDate;
    @FXML private TableColumn<TestResult, String> colPassage;
    @FXML private TableColumn<TestResult, String> colDifficulty;
    @FXML private TableColumn<TestResult, String> colDuration;
    @FXML private TableColumn<TestResult, Double> colWpm;
    @FXML private TableColumn<TestResult, Double> colAccuracy;
    @FXML private TableColumn<TestResult, Integer> colErrors;

    @FXML private TableView<LeaderboardEntry> leaderboardTable;
    @FXML private TableColumn<LeaderboardEntry, Integer> colRank;
    @FXML private TableColumn<LeaderboardEntry, String> colUser;
    @FXML private TableColumn<LeaderboardEntry, Double> colBestWpm;
    @FXML private TableColumn<LeaderboardEntry, Double> colBestAcc;
    @FXML private TableColumn<LeaderboardEntry, Integer> colTestsCount;

    private final ResultService resultService = new ResultService();

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        colPassage.setCellValueFactory(new PropertyValueFactory<>("passageTitle"));
        colDifficulty.setCellValueFactory(new PropertyValueFactory<>("difficultyLabel"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("formattedDuration"));
        colWpm.setCellValueFactory(new PropertyValueFactory<>("wpm"));
        colAccuracy.setCellValueFactory(new PropertyValueFactory<>("accuracy"));
        colErrors.setCellValueFactory(new PropertyValueFactory<>("errorCount"));

        colRank.setCellValueFactory(new PropertyValueFactory<>("rank"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colBestWpm.setCellValueFactory(new PropertyValueFactory<>("bestWpm"));
        colBestAcc.setCellValueFactory(new PropertyValueFactory<>("bestAccuracy"));
        colTestsCount.setCellValueFactory(new PropertyValueFactory<>("testsCompleted"));

        loadData();
    }

    private void loadData() {
        SessionContext ctx = SessionContext.getInstance();
        User user = ctx.getCurrentUser();

        UserStats stats = resultService.getUserStats(user, ctx.getSessionHistory());
        bestWpmLabel.setText(String.format("%.1f WPM", stats.getBestWpm()));
        bestAccLabel.setText(String.format("%.1f%%", stats.getBestAccuracy()));
        avgWpmLabel.setText(String.format("%.1f WPM", stats.getAverageWpm()));
        totalTestsLabel.setText(String.valueOf(stats.getTestsCompleted()));

        List<TestResult> history = resultService.getUserHistory(user, ctx.getSessionHistory());
        historyTable.setItems(FXCollections.observableArrayList(history));

        if (user.isGuest()) {
            historyNoticeLabel.setText("Showing attempts from your current Guest session. Sign in to persist history across sessions.");
        } else if (!DatabaseManager.getInstance().isAvailable()) {
            historyNoticeLabel.setText("MySQL is currently offline — showing in-memory session attempts.");
        } else {
            historyNoticeLabel.setText("Showing saved MySQL history for " + user.getUsername() + ".");
        }

        List<LeaderboardEntry> leaderboard = resultService.getLeaderboard(20);
        leaderboardTable.setItems(FXCollections.observableArrayList(leaderboard));
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    @FXML
    private void handleBackHome() {
        SceneNavigator.navigateTo("/fxml/home.fxml");
    }
}
