package com.financetracker;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class SettingsController {

    @FXML
    private Label usernameLabel;
    @FXML
    private Label userIdLabel;
    @FXML
    private ComboBox<String> themeComboBox;
    @FXML
    private ComboBox<String> currencyComboBox;

    @FXML
    public void initialize() {
        // Load user information
        String username = AuthenticationService.getInstance().getCurrentUsername();
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        
        usernameLabel.setText(username);
        userIdLabel.setText(String.valueOf(userId));
    }

    @FXML
    private void handleExportData() {
        showAlert("Coming Soon", "Export functionality will be available in a future update!", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleImportData() {
        showAlert("Coming Soon", "Import functionality will be available in a future update!", Alert.AlertType.INFORMATION);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}