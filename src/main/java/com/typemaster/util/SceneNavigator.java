package com.typemaster.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Handles FXML view loading and scene transitions on the primary JavaFX Stage.
 */
public final class SceneNavigator {

    private static Stage primaryStage;

    private SceneNavigator() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void navigateTo(String fxmlPath) {
        if (primaryStage == null) {
            throw new IllegalStateException("SceneNavigator has not been initialized with a Stage.");
        }
        try {
            URL fxmlUrl = SceneNavigator.class.getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IllegalStateException("FXML resource not found: " + fxmlPath);
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, AppConstants.DEFAULT_WINDOW_WIDTH, AppConstants.DEFAULT_WINDOW_HEIGHT);
                URL cssUrl = SceneNavigator.class.getResource("/css/styles.css");
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                }
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load view: " + fxmlPath, e);
        }
    }
}
