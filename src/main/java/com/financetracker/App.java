package com.financetracker;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Main application class.
 */
public class App extends Application {

    private static Stage stg;
    private static App appInstance;

    private static MainWindowController mainWindowController;

    @Override
    public void start(Stage primaryStage) throws IOException {
        stg = primaryStage;
        appInstance = this;
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.setTitle("FinanceTracker");

        // Load login screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/financetracker/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/com/financetracker/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static App getInstance() {
        return appInstance;
    }

    public static void changeScene(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
        Parent newRoot = loader.load();

        if (fxml.equals("/com/financetracker/main_window.fxml")) {
            mainWindowController = loader.getController();
        }

        final Scene scene;
        if (stg.getScene() == null) {
            scene = new Scene(newRoot);
            stg.setScene(scene);
        } else {
            scene = stg.getScene();
            // Apply fade out to current scene
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), scene.getRoot());
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> {
                scene.setRoot(newRoot);
                // Apply fade in to new scene
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300), newRoot);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fadeOut.play();
        }

        // REMOVED: "final Scene scene = stg.getScene();" This line was the error.
    }

    public static MainWindowController getMainWindowController() {
        return mainWindowController;
    }

    public static void setRoot(String fxml) throws IOException {
        changeScene("/com/financetracker/" + fxml + ".fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}