package com.financetracker;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private void handleLoginButton() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        System.out.println("Login attempt for user: " + username);
        
        AuthenticationService authService = AuthenticationService.getInstance();
        if (authService.login(username, password)) {
            System.out.println("Login successful, loading main window...");
            try {
                App.getInstance().changeScene("/com/financetracker/main_window.fxml");
                System.out.println("Main window loaded successfully");
            } catch (IOException e) {
                System.err.println("FATAL ERROR loading main application:");
                e.printStackTrace();
                errorMessageLabel.setText("Error loading main application: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("UNEXPECTED ERROR loading main application:");
                e.printStackTrace();
                errorMessageLabel.setText("Unexpected error: " + e.getMessage());
            }
        } else {
            System.out.println("Login failed - invalid credentials");
            errorMessageLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void handleRegisterButton() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        AuthenticationService authService = AuthenticationService.getInstance();
        if (authService.register(username, password)) {
            errorMessageLabel.setText("Registration successful! Please log in.");
            usernameField.clear();
            passwordField.clear();
        } else {
            errorMessageLabel.setText("Registration failed. Username might be taken or an error occurred.");
        }
    }
}
