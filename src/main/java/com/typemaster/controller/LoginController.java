package com.typemaster.controller;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.exception.TypeMasterException;
import com.typemaster.model.User;
import com.typemaster.model.UserRole;
import com.typemaster.service.AuthService;
import com.typemaster.util.SceneNavigator;
import com.typemaster.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Controller for user login, registration, password reset, and guest access.
 */
public class LoginController {

    @FXML private Label dbStatusLabel;
    @FXML private Button retryDbButton;
    @FXML private Label cardTitleLabel;
    @FXML private Label cardSubtitleLabel;
    @FXML private TabPane authTabPane;
    @FXML private Tab loginTab;
    @FXML private TextField loginIdentifierField;
    @FXML private PasswordField loginPasswordField;

    @FXML private TextField regUsernameField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmField;
    @FXML private ComboBox<UserRole> regRoleCombo;

    @FXML private VBox resetPasswordBox;
    @FXML private TextField resetUsernameField;
    @FXML private TextField resetEmailField;
    @FXML private PasswordField resetNewPasswordField;
    @FXML private PasswordField resetConfirmPasswordField;

    @FXML private Label feedbackLabel;

    private final AuthService authService = new AuthService();
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    @FXML
    public void initialize() {
        regRoleCombo.setItems(FXCollections.observableArrayList(UserRole.STUDENT, UserRole.ADMIN));
        regRoleCombo.getSelectionModel().select(UserRole.STUDENT);
        updateDbStatusUI();
    }

    @FXML
    private void handleRetryDb() {
        dbManager.initializeIfAvailable();
        updateDbStatusUI();
        if (dbManager.isAvailable()) {
            showSuccess("Connected to MySQL database successfully.");
        } else {
            showError("MySQL unavailable (" + dbManager.getLastErrorMessage() + "). You can still use Guest Mode.");
        }
    }

    @FXML
    private void handleLogin() {
        clearFeedback();
        if (!dbManager.isAvailable()) {
            showError("MySQL is not connected. Please start MySQL (or click Retry DB), or use Guest Mode below.");
            return;
        }
        try {
            User user = authService.login(
                    loginIdentifierField.getText(),
                    loginPasswordField.getText()
            );
            SessionContext.getInstance().resetForUser(user);
            SceneNavigator.navigateTo("/fxml/home.fxml");
        } catch (TypeMasterException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        clearFeedback();
        if (!dbManager.isAvailable()) {
            showError("MySQL is not connected. Registration requires MySQL, or continue as Guest below.");
            return;
        }
        try {
            UserRole selectedRole = regRoleCombo.getValue() == null ? UserRole.STUDENT : regRoleCombo.getValue();
            User user = authService.register(
                    regUsernameField.getText(),
                    regEmailField.getText(),
                    regPasswordField.getText(),
                    regConfirmField.getText(),
                    selectedRole
            );
            SessionContext.getInstance().resetForUser(user);
            SceneNavigator.navigateTo("/fxml/home.fxml");
        } catch (TypeMasterException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleOpenForgotPassword() {
        clearFeedback();
        authTabPane.setVisible(false);
        authTabPane.setManaged(false);
        resetPasswordBox.setVisible(true);
        resetPasswordBox.setManaged(true);

        cardTitleLabel.setText("Reset Password");
        cardSubtitleLabel.setText("Verify your username and registered email to set a new password.");

        String typedIdentifier = loginIdentifierField.getText();
        if (typedIdentifier != null && !typedIdentifier.trim().isEmpty()) {
            if (typedIdentifier.contains("@")) {
                resetEmailField.setText(typedIdentifier.trim());
            } else {
                resetUsernameField.setText(typedIdentifier.trim());
            }
        }
    }

    @FXML
    private void handleResetPassword() {
        clearFeedback();
        if (!dbManager.isAvailable()) {
            showError("MySQL is not connected. Password reset requires MySQL to be running.");
            return;
        }
        try {
            authService.resetPassword(
                    resetUsernameField.getText(),
                    resetEmailField.getText(),
                    resetNewPasswordField.getText(),
                    resetConfirmPasswordField.getText()
            );
            String verifiedUsername = resetUsernameField.getText().trim();
            clearResetFields();
            showAuthTabs();
            authTabPane.getSelectionModel().select(loginTab);
            loginIdentifierField.setText(verifiedUsername);
            loginPasswordField.clear();
            showSuccess("Password updated successfully! You can now sign in with your new password.");
        } catch (TypeMasterException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBackToSignIn() {
        clearFeedback();
        clearResetFields();
        showAuthTabs();
        authTabPane.getSelectionModel().select(loginTab);
    }

    @FXML
    private void handleGuestLogin() {
        User guest = authService.continueAsGuest();
        SessionContext.getInstance().resetForUser(guest);
        SceneNavigator.navigateTo("/fxml/home.fxml");
    }

    private void showAuthTabs() {
        resetPasswordBox.setVisible(false);
        resetPasswordBox.setManaged(false);
        authTabPane.setVisible(true);
        authTabPane.setManaged(true);
        cardTitleLabel.setText("Welcome to TypeMaster");
        cardSubtitleLabel.setText("Sign in to track your WPM and accuracy history, or jump straight into Guest Mode.");
    }

    private void clearResetFields() {
        resetUsernameField.clear();
        resetEmailField.clear();
        resetNewPasswordField.clear();
        resetConfirmPasswordField.clear();
    }

    private void updateDbStatusUI() {
        boolean online = dbManager.isAvailable();
        dbStatusLabel.getStyleClass().removeAll("badge-online", "badge-offline");
        if (online) {
            dbStatusLabel.setText("MySQL Connected");
            dbStatusLabel.getStyleClass().add("badge-online");
            retryDbButton.setVisible(false);
            retryDbButton.setManaged(false);
        } else {
            dbStatusLabel.setText("Offline / Guest Ready");
            dbStatusLabel.getStyleClass().add("badge-offline");
            retryDbButton.setVisible(true);
            retryDbButton.setManaged(true);
        }
    }

    private void showError(String message) {
        feedbackLabel.getStyleClass().removeAll("info-label", "error-label", "success-label");
        feedbackLabel.getStyleClass().add("error-label");
        feedbackLabel.setText(message);
        feedbackLabel.setManaged(true);
        feedbackLabel.setVisible(true);
    }

    private void showSuccess(String message) {
        feedbackLabel.getStyleClass().removeAll("info-label", "error-label", "success-label");
        feedbackLabel.getStyleClass().add("success-label");
        feedbackLabel.setText(message);
        feedbackLabel.setManaged(true);
        feedbackLabel.setVisible(true);
    }

    private void clearFeedback() {
        feedbackLabel.setText("");
        feedbackLabel.setManaged(false);
        feedbackLabel.setVisible(false);
    }
}
