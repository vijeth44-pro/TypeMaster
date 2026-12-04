package com.typemaster;

import com.typemaster.dao.DatabaseManager;
import com.typemaster.util.AppConstants;
import com.typemaster.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the TypeMaster JavaFX desktop application.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.getInstance().initializeIfAvailable();

        SceneNavigator.init(primaryStage);
        primaryStage.setTitle(AppConstants.APP_TITLE + " — Typing Speed Test & Performance Tracker");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(640);

        SceneNavigator.navigateTo("/fxml/login.fxml");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
