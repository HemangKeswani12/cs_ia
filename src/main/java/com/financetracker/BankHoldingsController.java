package com.financetracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class BankHoldingsController {

    @FXML
    private TableView<BankHolding> holdingsTable;
    @FXML
    private TableColumn<BankHolding, String> accountTypeColumn;
    @FXML
    private TableColumn<BankHolding, Double> principalColumn;
    @FXML
    private TableColumn<BankHolding, Double> rateColumn;
    @FXML
    private TableColumn<BankHolding, String> startDateColumn;
    @FXML
    private TableColumn<BankHolding, Double> currentValueColumn;
    @FXML
    private BarChart<String, Number> holdingsBarChart;
    @FXML
    private ComboBox<String> accountTypeComboBox;
    @FXML
    private TextField principalField;
    @FXML
    private TextField rateField;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private Label totalBankHoldingsLabel;
    @FXML
    private Label totalInterestLabel;

    // Calculator fields
    @FXML
    private TextField siPrincipalField;
    @FXML
    private TextField siRateField;
    @FXML
    private TextField siTimeField;
    @FXML
    private Label siResultLabel;
    @FXML
    private TextField ciPrincipalField;
    @FXML
    private TextField ciRateField;
    @FXML
    private TextField ciTimeField;
    @FXML
    private TextField ciNField;
    @FXML
    private Label ciResultLabel;

    private final ObservableList<BankHolding> holdingsData = FXCollections.observableArrayList();

    public static class BankHolding {
        private final SimpleStringProperty accountType;
        private final SimpleDoubleProperty principal;
        private final SimpleDoubleProperty rate;
        private final SimpleStringProperty startDate;
        private final SimpleDoubleProperty currentValue;

        public BankHolding(String accountType, double principal, double rate, String startDate, double currentValue) {
            this.accountType = new SimpleStringProperty(accountType);
            this.principal = new SimpleDoubleProperty(principal);
            this.rate = new SimpleDoubleProperty(rate);
            this.startDate = new SimpleStringProperty(startDate);
            this.currentValue = new SimpleDoubleProperty(currentValue);
        }

        public String getAccountType() { return accountType.get(); }
        public double getPrincipal() { return principal.get(); }
        public double getRate() { return rate.get(); }
        public String getStartDate() { return startDate.get(); }
        public double getCurrentValue() { return currentValue.get(); }
    }

    @FXML
    public void initialize() {
        // Setup account types
        accountTypeComboBox.setItems(FXCollections.observableArrayList(
            "Savings Account", "Fixed Deposit", "Certificate of Deposit", 
            "Money Market Account", "High-Yield Savings", "Other"
        ));

        // Setup table columns
        accountTypeColumn.setCellValueFactory(cellData -> cellData.getValue().accountType);
        principalColumn.setCellValueFactory(cellData -> cellData.getValue().principal.asObject());
        rateColumn.setCellValueFactory(cellData -> cellData.getValue().rate.asObject());
        startDateColumn.setCellValueFactory(cellData -> cellData.getValue().startDate);
        currentValueColumn.setCellValueFactory(cellData -> cellData.getValue().currentValue.asObject());

        // Format currency columns
        principalColumn.setCellFactory(col -> new TableCell<BankHolding, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("$%.2f", amount));
            }
        });

        currentValueColumn.setCellFactory(col -> new TableCell<BankHolding, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("$%.2f", amount));
            }
        });

        // Set placeholder
        holdingsTable.setPlaceholder(new Label("No bank holdings yet. Add your first account!"));

        // Load data
        loadHoldingsData();
        holdingsTable.setItems(holdingsData);
        updateSummary();
        updateChart();
    }

    private void loadHoldingsData() {
        holdingsData.clear();
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        String sql = "SELECT account_type, principal, interest_rate, start_date FROM bank_holdings WHERE user_id = ?";

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String accountType = rs.getString("account_type");
                double principal = rs.getDouble("principal");
                double rate = rs.getDouble("interest_rate");
                String startDate = rs.getString("start_date");
                
                // Calculate current value
                long years = ChronoUnit.YEARS.between(LocalDate.parse(startDate), LocalDate.now());
                double currentValue = principal * (1 + (rate / 100) * Math.max(years, 1));

                holdingsData.add(new BankHolding(accountType, principal, rate, startDate, currentValue));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        // Add placeholder data if empty
        if (holdingsData.isEmpty()) {
            holdingsData.add(new BankHolding("Savings Account", 5000, 2.5, "2024-01-01", 5125));
            holdingsData.add(new BankHolding("Fixed Deposit", 10000, 4.0, "2023-06-01", 10600));
            holdingsData.add(new BankHolding("Money Market", 7500, 3.5, "2024-03-01", 7656));
        }
    }

    private void updateSummary() {
        double totalPrincipal = 0;
        double totalCurrent = 0;

        for (BankHolding holding : holdingsData) {
            totalPrincipal += holding.getPrincipal();
            totalCurrent += holding.getCurrentValue();
        }

        double totalInterest = totalCurrent - totalPrincipal;

        totalBankHoldingsLabel.setText(String.format("$%.2f", totalCurrent));
        totalInterestLabel.setText(String.format("$%.2f", totalInterest));
    }

    private void updateChart() {
        XYChart.Series<String, Number> principalSeries = new XYChart.Series<>();
        principalSeries.setName("Principal");
        
        XYChart.Series<String, Number> currentSeries = new XYChart.Series<>();
        currentSeries.setName("Current Value");

        for (BankHolding holding : holdingsData) {
            principalSeries.getData().add(new XYChart.Data<>(holding.getAccountType(), holding.getPrincipal()));
            currentSeries.getData().add(new XYChart.Data<>(holding.getAccountType(), holding.getCurrentValue()));
        }

        holdingsBarChart.getData().clear();
        holdingsBarChart.getData().addAll(principalSeries, currentSeries);
    }

    @FXML
    private void handleAddHolding() {
        try {
            String accountType = accountTypeComboBox.getValue();
            double principal = Double.parseDouble(principalField.getText());
            double rate = Double.parseDouble(rateField.getText());
            LocalDate startDate = startDatePicker.getValue();
            int userId = AuthenticationService.getInstance().getCurrentUserId();

            if (accountType == null || startDate == null) {
                showAlert("Validation Error", "Please fill in all fields!", Alert.AlertType.WARNING);
                return;
            }

            String sql = "INSERT INTO bank_holdings(user_id, account_type, principal, interest_rate, start_date) VALUES(?,?,?,?,?)";

            try (Connection conn = DatabaseService.getInstance().getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, accountType);
                pstmt.setDouble(3, principal);
                pstmt.setDouble(4, rate);
                pstmt.setString(5, startDate.toString());
                pstmt.executeUpdate();

                // Reload data
                loadHoldingsData();
                updateSummary();
                updateChart();
                App.getMainWindowController().updateHoldingValue();

                // Clear fields
                accountTypeComboBox.setValue(null);
                principalField.clear();
                rateField.clear();
                startDatePicker.setValue(null);

                showAlert("Success", "Bank holding added successfully!", Alert.AlertType.INFORMATION);

            } catch (SQLException e) {
                showAlert("Error", "Failed to add holding: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numbers!", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void calculateSimpleInterest() {
        try {
            double principal = Double.parseDouble(siPrincipalField.getText());
            double rate = Double.parseDouble(siRateField.getText()) / 100;
            double time = Double.parseDouble(siTimeField.getText());
            double interest = principal * rate * time;
            double amount = principal + interest;
            siResultLabel.setText(String.format("Interest: $%.2f | Total Amount: $%.2f", interest, amount));
            siResultLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-size: 15px; -fx-font-weight: bold;");
        } catch (NumberFormatException e) {
            siResultLabel.setText("Invalid input. Please enter numbers.");
            siResultLabel.setStyle("-fx-text-fill: #FF5555;");
        }
    }

    @FXML
    private void calculateCompoundInterest() {
        try {
            double principal = Double.parseDouble(ciPrincipalField.getText());
            double rate = Double.parseDouble(ciRateField.getText()) / 100;
            double time = Double.parseDouble(ciTimeField.getText());
            double n = Double.parseDouble(ciNField.getText());
            double amount = principal * Math.pow((1 + (rate / n)), (n * time));
            double interest = amount - principal;
            ciResultLabel.setText(String.format("Interest: $%.2f | Total Amount: $%.2f", interest, amount));
            ciResultLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-size: 15px; -fx-font-weight: bold;");
        } catch (NumberFormatException e) {
            ciResultLabel.setText("Invalid input. Please enter numbers.");
            ciResultLabel.setStyle("-fx-text-fill: #FF5555;");
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}