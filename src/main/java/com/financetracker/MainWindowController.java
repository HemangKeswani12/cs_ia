package com.financetracker;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainWindowController {

    @FXML
    private StackPane contentArea;
    @FXML
    private Label holdingValueLabel;

    // History panel fields
    @FXML
    private ComboBox<String> historyTimeframeComboBox;
    @FXML
    private LineChart<String, Number> historyLineChart;
    @FXML
    private Label periodIncomeLabel;
    @FXML
    private Label periodExpenseLabel;
    @FXML
    private Label periodNetLabel;

    private DashboardController currentDashboardController;

    @FXML
    public void initialize() {
        System.out.println("MainWindowController initialize() called");
        
        try {
            // Initialize history timeframe options
            if (historyTimeframeComboBox != null) {
                historyTimeframeComboBox.setItems(FXCollections.observableArrayList(
                    "Last 7 Days", "Last 30 Days", "Last 3 Months", "Last 6 Months", "Last Year"
                ));
                historyTimeframeComboBox.setValue("Last 30 Days");
                historyTimeframeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateHistoryChart());
            }

            // Update holding value
            try {
                if (holdingValueLabel != null) {
                    updateHoldingValue();
                    System.out.println("Holding value updated");
                }
            } catch (Exception e) {
                System.err.println("Error updating holding value: " + e.getMessage());
                e.printStackTrace();
            }

            // Process recurring transactions
            try {
                processRecurringTransactions();
                System.out.println("Recurring transactions processed");
            } catch (Exception e) {
                System.err.println("Error processing recurring transactions: " + e.getMessage());
                e.printStackTrace();
            }

            // Update history chart
            try {
                updateHistoryChart();
                System.out.println("History chart updated");
            } catch (Exception e) {
                System.err.println("Error updating history chart: " + e.getMessage());
                e.printStackTrace();
            }

            // Load dashboard initially
            try {
                if (contentArea != null) {
                    handleDashboardButton();
                    System.out.println("Dashboard loaded successfully");
                } else {
                    System.err.println("ERROR: contentArea is null, cannot load dashboard");
                }
            } catch (Exception e) {
                System.err.println("Error loading dashboard: " + e.getMessage());
                e.printStackTrace();
            }
            
            System.out.println("MainWindowController initialization completed");
        } catch (Exception e) {
            System.err.println("FATAL ERROR in MainWindowController.initialize(): " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateHistoryChart() {
        if (historyLineChart == null || historyTimeframeComboBox == null) return;
        
        String timeframe = historyTimeframeComboBox.getValue();
        int daysBack = 30; // default
        
        switch (timeframe) {
            case "Last 7 Days": daysBack = 7; break;
            case "Last 30 Days": daysBack = 30; break;
            case "Last 3 Months": daysBack = 90; break;
            case "Last 6 Months": daysBack = 180; break;
            case "Last Year": daysBack = 365; break;
        }
        
        LocalDate startDate = LocalDate.now().minusDays(daysBack);
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        
        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Income");
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expenses");
        
        double totalIncome = 0;
        double totalExpense = 0;
        
        String sql = "SELECT date, type, amount FROM transactions WHERE user_id = ? AND date >= ? ORDER BY date";
        
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, startDate.toString());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                LocalDate date = LocalDate.parse(rs.getString("date"));
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                
                String dateLabel = date.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd"));
                
                if (type.equals("Income")) {
                    incomeSeries.getData().add(new XYChart.Data<>(dateLabel, amount));
                    totalIncome += amount;
                } else {
                    expenseSeries.getData().add(new XYChart.Data<>(dateLabel, amount));
                    totalExpense += amount;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading history chart: " + e.getMessage());
        }
        
        historyLineChart.getData().clear();
        historyLineChart.getData().addAll(incomeSeries, expenseSeries);
        
        // Update period labels
        if (periodIncomeLabel != null) {
            periodIncomeLabel.setText(String.format("$%.2f", totalIncome));
        }
        if (periodExpenseLabel != null) {
            periodExpenseLabel.setText(String.format("$%.2f", totalExpense));
        }
        if (periodNetLabel != null) {
            periodNetLabel.setText(String.format("$%.2f", totalIncome - totalExpense));
        }
    }

    private void processRecurringTransactions() {
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        String sql = "SELECT * FROM transactions WHERE user_id = ? AND recurring = 1";
        
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                LocalDate lastDate = LocalDate.parse(rs.getString("date"));
                String frequency = rs.getString("recurring_frequency");
                LocalDate today = LocalDate.now();
                
                LocalDate nextDate = calculateNextRecurringDate(lastDate, frequency);
                
                // Create new transactions for dates between lastDate and today
                while (nextDate.isBefore(today) || nextDate.isEqual(today)) {
                    createRecurringTransaction(rs, nextDate, conn);
                    nextDate = calculateNextRecurringDate(nextDate, frequency);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error processing recurring transactions: " + e.getMessage());
        }
    }

    private LocalDate calculateNextRecurringDate(LocalDate currentDate, String frequency) {
        switch (frequency) {
            case "Daily":
                return currentDate.plusDays(1);
            case "Weekly":
                return currentDate.plusWeeks(1);
            case "Biweekly":
                return currentDate.plusWeeks(2);
            case "Monthly":
                return currentDate.plusMonths(1);
            case "Yearly":
                return currentDate.plusYears(1);
            default:
                return currentDate.plusMonths(1);
        }
    }

    private void createRecurringTransaction(ResultSet originalRs, LocalDate newDate, Connection conn) throws SQLException {
        // Check if transaction already exists for this date
        String checkSql = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND date = ? AND description = ? AND amount = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, originalRs.getInt("user_id"));
            checkStmt.setString(2, newDate.toString());
            checkStmt.setString(3, originalRs.getString("description"));
            checkStmt.setDouble(4, originalRs.getDouble("amount"));
            ResultSet checkRs = checkStmt.executeQuery();
            if (checkRs.next() && checkRs.getInt(1) > 0) {
                return; // Transaction already exists
            }
        }

        String insertSql = "INSERT INTO transactions(user_id, type, amount, category, description, date, recurring, recurring_frequency, mood) VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            pstmt.setInt(1, originalRs.getInt("user_id"));
            pstmt.setString(2, originalRs.getString("type"));
            pstmt.setDouble(3, originalRs.getDouble("amount"));
            pstmt.setString(4, originalRs.getString("category"));
            pstmt.setString(5, originalRs.getString("description"));
            pstmt.setString(6, newDate.toString());
            pstmt.setBoolean(7, true);
            pstmt.setString(8, originalRs.getString("recurring_frequency"));
            pstmt.setString(9, originalRs.getString("mood"));
            pstmt.executeUpdate();
        }
    }

    public void updateHoldingValue() {
        double totalIncome = 0;
        double totalExpense = 0;
        double totalStockValue = 0;
        double totalBankHoldings = 0;
        int userId = AuthenticationService.getInstance().getCurrentUserId();

        // Get total income and expense
        String transactionSql = "SELECT type, amount FROM transactions WHERE user_id = ?";
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(transactionSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                if (rs.getString("type").equals("Income")) {
                    totalIncome += rs.getDouble("amount");
                } else {
                    totalExpense += rs.getDouble("amount");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        // Get total stock value
        String stockSql = "SELECT investment_price FROM stock_portfolio WHERE user_id = ?";
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(stockSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                totalStockValue += rs.getDouble("investment_price");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        // Get total bank holdings
        String bankSql = "SELECT principal, interest_rate, start_date FROM bank_holdings WHERE user_id = ?";
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(bankSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                double principal = rs.getDouble("principal");
                double rate = rs.getDouble("interest_rate") / 100;
                LocalDate startDate = LocalDate.parse(rs.getString("start_date"));
                long years = ChronoUnit.YEARS.between(startDate, LocalDate.now());
                totalBankHoldings += principal * (1 + rate * years);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        double holdingValue = totalStockValue + totalBankHoldings + (totalIncome - totalExpense);
        if (holdingValueLabel != null) {
            holdingValueLabel.setText(String.format("$%.2f", holdingValue));
        }
    }


    @FXML
    private void handleLogout() throws IOException {
        AuthenticationService.getInstance().logout();
        App.setRoot("login");
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleDashboardButton() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/financetracker/dashboard.fxml"));
            Parent view = loader.load();
            currentDashboardController = loader.getController();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleStocksButton() {
        showView("/com/financetracker/stock_portfolio_view.fxml");
    }

    @FXML
    private void handleNewsButton() {
        showView("/com/financetracker/news_view.fxml");
    }

    @FXML
    private void handleProjectionsButton() {
        showView("/com/financetracker/projections_view.fxml");
    }

    @FXML
    private void handleMoodLogButton() {
        showView("/com/financetracker/mood_log_view.fxml");
    }

    @FXML
    private void handleBankHoldingsButton() {
        showView("/com/financetracker/bank_holdings_view.fxml");
    }

    @FXML
    private void handleSettingsButton() {
        showView("/com/financetracker/settings_view.fxml");
    }

    private void showView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}