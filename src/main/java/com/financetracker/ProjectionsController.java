package com.financetracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProjectionsController {

    @FXML
    private LineChart<String, Number> projectionChart;
    @FXML
    private TextField monthlyIncomeField;
    @FXML
    private TextField savingsRateField;
    @FXML
    private TextField investmentReturnField;
    @FXML
    private ComboBox<String> timeHorizonComboBox;
    @FXML
    private Label currentHoldingsLabel;
    @FXML
    private Label projectedValueLabel;
    @FXML
    private Label avgMonthlyExpenseLabel;
    @FXML
    private Label avgMonthlyIncomeLabel;
    @FXML
    private Label netMonthlyCashflowLabel;

    @FXML
    public void initialize() {
        timeHorizonComboBox.setItems(FXCollections.observableArrayList(
            "6 Months", "1 Year", "2 Years", "5 Years", "10 Years"
        ));
        timeHorizonComboBox.setValue("1 Year");

        // Set default values
        monthlyIncomeField.setText("0");
        savingsRateField.setText("5");
        investmentReturnField.setText("7");

        calculateCurrentStats();
        generateProjection();
    }

    @FXML
    private void handleGenerateProjection() {
        generateProjection();
    }

    private void calculateCurrentStats() {
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        double totalIncome = 0;
        double totalExpense = 0;
        int incomeCount = 0;
        int expenseCount = 0;

        String sql = "SELECT type, amount, date FROM transactions WHERE user_id = ?";
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                if (rs.getString("type").equals("Income")) {
                    totalIncome += rs.getDouble("amount");
                    incomeCount++;
                } else {
                    totalExpense += rs.getDouble("amount");
                    expenseCount++;
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        // Get stock value
        double totalStocks = 0;
        String stockSql = "SELECT SUM(investment_price) as total FROM stock_portfolio WHERE user_id = ?";
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(stockSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                totalStocks = rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        // Get bank holdings with interest
        double totalBankHoldings = 0;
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

        double currentHoldings = totalStocks + totalBankHoldings + (totalIncome - totalExpense);
        double avgMonthlyIncome = incomeCount > 0 ? totalIncome / incomeCount : 0;
        double avgMonthlyExpense = expenseCount > 0 ? totalExpense / expenseCount : 0;
        double netMonthlyCashflow = avgMonthlyIncome - avgMonthlyExpense;

        currentHoldingsLabel.setText(String.format("$%.2f", currentHoldings));
        avgMonthlyIncomeLabel.setText(String.format("$%.2f", avgMonthlyIncome));
        avgMonthlyExpenseLabel.setText(String.format("$%.2f", avgMonthlyExpense));
        netMonthlyCashflowLabel.setText(String.format("$%.2f", netMonthlyCashflow));

        // Auto-fill monthly income if not set
        if (monthlyIncomeField.getText().equals("0") && avgMonthlyIncome > 0) {
            monthlyIncomeField.setText(String.format("%.2f", avgMonthlyIncome));
        }
    }

    private void generateProjection() {
        try {
            double currentHoldings = Double.parseDouble(currentHoldingsLabel.getText().replace("$", "").replace(",", ""));
            double monthlyIncome = Double.parseDouble(monthlyIncomeField.getText());
            double avgMonthlyExpense = Double.parseDouble(avgMonthlyExpenseLabel.getText().replace("$", "").replace(",", ""));
            double savingsRate = Double.parseDouble(savingsRateField.getText()) / 100;
            double annualReturn = Double.parseDouble(investmentReturnField.getText()) / 100;
            double monthlyReturn = Math.pow(1 + annualReturn, 1.0/12) - 1;

            int months = getMonthsFromHorizon(timeHorizonComboBox.getValue());

            XYChart.Series<String, Number> conservativeSeries = new XYChart.Series<>();
            conservativeSeries.setName("Conservative (2% return)");
            
            XYChart.Series<String, Number> moderateSeries = new XYChart.Series<>();
            moderateSeries.setName("Moderate (Expected)");
            
            XYChart.Series<String, Number> aggressiveSeries = new XYChart.Series<>();
            aggressiveSeries.setName("Aggressive (10% return)");

            LocalDate startDate = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yy");

            double monthlySavings = Math.max(0, monthlyIncome - avgMonthlyExpense);
            double monthlyInvestment = monthlySavings * savingsRate;

            // Conservative projection (2% annual return)
            double conservativeValue = currentHoldings;
            double conservativeMonthlyReturn = Math.pow(1.02, 1.0/12) - 1;

            // Moderate projection (user input)
            double moderateValue = currentHoldings;

            // Aggressive projection (10% annual return)
            double aggressiveValue = currentHoldings;
            double aggressiveMonthlyReturn = Math.pow(1.10, 1.0/12) - 1;

            for (int i = 0; i <= months; i++) {
                LocalDate date = startDate.plusMonths(i);
                String dateStr = date.format(formatter);

                // Only add data points every 3 months for readability (or every month if less than 12 months)
                if (i % (months <= 12 ? 1 : 3) == 0 || i == months) {
                    conservativeSeries.getData().add(new XYChart.Data<>(dateStr, conservativeValue));
                    moderateSeries.getData().add(new XYChart.Data<>(dateStr, moderateValue));
                    aggressiveSeries.getData().add(new XYChart.Data<>(dateStr, aggressiveValue));
                }

                // Calculate next month values
                conservativeValue = (conservativeValue + monthlyInvestment) * (1 + conservativeMonthlyReturn);
                moderateValue = (moderateValue + monthlyInvestment) * (1 + monthlyReturn);
                aggressiveValue = (aggressiveValue + monthlyInvestment) * (1 + aggressiveMonthlyReturn);
            }

            projectionChart.getData().clear();
            projectionChart.getData().addAll(conservativeSeries, moderateSeries, aggressiveSeries);

            // Update projected value label with moderate scenario
            projectedValueLabel.setText(String.format("$%.2f", moderateValue));

        } catch (NumberFormatException e) {
            projectedValueLabel.setText("Invalid input");
        }
    }

    private int getMonthsFromHorizon(String horizon) {
        switch (horizon) {
            case "6 Months": return 6;
            case "1 Year": return 12;
            case "2 Years": return 24;
            case "5 Years": return 60;
            case "10 Years": return 120;
            default: return 12;
        }
    }
}