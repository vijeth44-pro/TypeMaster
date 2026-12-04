package com.typemaster.controller;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.exception.TypeMasterException;
import com.typemaster.model.Difficulty;
import com.typemaster.model.TypingPassage;
import com.typemaster.model.User;
import com.typemaster.service.PassageService;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Admin-only controller for adding and deleting typing passages in MySQL.
 */
public class AdminPassagesController {

    @FXML private TableView<TypingPassage> passagesTable;
    @FXML private TableColumn<TypingPassage, Integer> colId;
    @FXML private TableColumn<TypingPassage, Difficulty> colDifficulty;
    @FXML private TableColumn<TypingPassage, String> colTitle;
    @FXML private TableColumn<TypingPassage, String> colText;

    @FXML private TextField titleField;
    @FXML private ComboBox<Difficulty> difficultyCombo;
    @FXML private TextArea passageTextArea;
    @FXML private Label adminFeedbackLabel;

    private final PassageService passageService = new PassageService();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("passageId"));
        colDifficulty.setCellValueFactory(new PropertyValueFactory<>("difficulty"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colText.setCellValueFactory(new PropertyValueFactory<>("passageText"));

        difficultyCombo.setItems(FXCollections.observableArrayList(Difficulty.values()));
        difficultyCombo.getSelectionModel().select(Difficulty.MEDIUM);

        loadPassages();
    }

    private void loadPassages() {
        passagesTable.setItems(FXCollections.observableArrayList(passageService.getAllPassages()));
    }

    @FXML
    private void handleAddPassage() {
        clearFeedback();
        if (!DatabaseManager.getInstance().isAvailable()) {
            showError("MySQL must be connected to add persistent passages.");
            return;
        }
        User actor = SessionContext.getInstance().getCurrentUser();
        try {
            passageService.addPassage(
                    titleField.getText(),
                    passageTextArea.getText(),
                    difficultyCombo.getValue(),
                    actor
            );
            titleField.clear();
            passageTextArea.clear();
            loadPassages();
            showInfo("Passage added successfully.");
        } catch (TypeMasterException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSelected() {
        clearFeedback();
        TypingPassage selected = passagesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a passage from the table first.");
            return;
        }
        if (!DatabaseManager.getInstance().isAvailable()) {
            showError("MySQL must be connected to delete passages.");
            return;
        }
        try {
            boolean deleted = passageService.deletePassage(
                    selected.getPassageId(),
                    SessionContext.getInstance().getCurrentUser()
            );
            if (deleted) {
                loadPassages();
                showInfo("Deleted passage '" + selected.getTitle() + "'.");
            } else {
                showError("Passage could not be deleted.");
            }
        } catch (TypeMasterException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBackHome() {
        SceneNavigator.navigateTo("/fxml/home.fxml");
    }

    private void showError(String msg) {
        adminFeedbackLabel.getStyleClass().removeAll("info-label", "error-label");
        adminFeedbackLabel.getStyleClass().add("error-label");
        adminFeedbackLabel.setText(msg);
        adminFeedbackLabel.setManaged(true);
        adminFeedbackLabel.setVisible(true);
    }

    private void showInfo(String msg) {
        adminFeedbackLabel.getStyleClass().removeAll("info-label", "error-label");
        adminFeedbackLabel.getStyleClass().add("info-label");
        adminFeedbackLabel.setText(msg);
        adminFeedbackLabel.setManaged(true);
        adminFeedbackLabel.setVisible(true);
    }

    private void clearFeedback() {
        adminFeedbackLabel.setText("");
        adminFeedbackLabel.setManaged(false);
        adminFeedbackLabel.setVisible(false);
    }
}
