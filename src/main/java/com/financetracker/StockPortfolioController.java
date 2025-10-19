package com.financetracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class StockPortfolioController {

    @FXML
    private PieChart portfolioPieChart;
    @FXML
    private TableView<Stock> portfolioTable;
    @FXML
    private TableColumn<Stock, String> tickerColumn;
    @FXML
    private TableColumn<Stock, String> categoryColumn;
    @FXML
    private TableColumn<Stock, LocalDate> investmentDateColumn;
    @FXML
    private TableColumn<Stock, Double> investmentPriceColumn;
    @FXML
    private TableColumn<Stock, Double> currentValueColumn;
    @FXML
    private TableColumn<Stock, Double> roiColumn;
    @FXML
    private TableColumn<Stock, Double> profitColumn;

    @FXML
    private TextField tickerField;
    @FXML
    private ComboBox<String> categoryComboBox;
    @FXML
    private DatePicker investmentDatePicker;
    @FXML
    private TextField investmentPriceField;
    @FXML
    private Label totalInvestedLabel;
    @FXML
    private Label currentValueLabel;
    @FXML
    private Label totalProfitLabel;
    @FXML
    private Label errorMessageLabel;

    private final ObservableList<Stock> portfolioData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        createTable();
        
        // Load categories
        categoryComboBox.setItems(FXCollections.observableArrayList(
            "Personal", "Work", "Investment", "Retirement", "Education", "Other"
        ));

        // Set up the columns in the table
        tickerColumn.setCellValueFactory(new PropertyValueFactory<>("ticker"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        investmentDateColumn.setCellValueFactory(new PropertyValueFactory<>("investmentDate"));
        investmentPriceColumn.setCellValueFactory(new PropertyValueFactory<>("investmentPrice"));
        currentValueColumn.setCellValueFactory(new PropertyValueFactory<>("currentValue"));
        roiColumn.setCellValueFactory(new PropertyValueFactory<>("roi"));
        profitColumn.setCellValueFactory(new PropertyValueFactory<>("profit"));

        // Format currency columns
        investmentPriceColumn.setCellFactory(col -> new TableCell<Stock, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", amount));
                }
            }
        });

        currentValueColumn.setCellFactory(col -> new TableCell<Stock, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", amount));
                }
            }
        });

        roiColumn.setCellFactory(col -> new TableCell<Stock, Double>() {
            @Override
            protected void updateItem(Double roi, boolean empty) {
                super.updateItem(roi, empty);
                if (empty || roi == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.2f%%", roi));
                    if (roi > 0) {
                        setStyle("-fx-text-fill: #00FF00; -fx-font-weight: bold;");
                    } else if (roi < 0) {
                        setStyle("-fx-text-fill: #FF5555; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #FFFFFF;");
                    }
                }
            }
        });

        profitColumn.setCellFactory(col -> new TableCell<Stock, Double>() {
            @Override
            protected void updateItem(Double profit, boolean empty) {
                super.updateItem(profit, empty);
                if (empty || profit == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("$%.2f", profit));
                    if (profit > 0) {
                        setStyle("-fx-text-fill: #00FF00; -fx-font-weight: bold;");
                    } else if (profit < 0) {
                        setStyle("-fx-text-fill: #FF5555; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #FFFFFF;");
                    }
                }
            }
        });

        // Set placeholder
        portfolioTable.setPlaceholder(new Label("No stocks in portfolio. Add your first investment!"));

        // Load data
        loadPortfolioData();

        // Set the items in the table
        portfolioTable.setItems(portfolioData);

        // Update summary and chart
        updateSummary();
        loadPortfolioPieChart();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS stock_portfolio (\n"
                + " id integer PRIMARY KEY AUTOINCREMENT,\n"
                + " user_id integer NOT NULL,\n"
                + " ticker text NOT NULL,\n"
                + " investment_date text NOT NULL,\n"
                + " investment_price real NOT NULL,\n"
                + " category text\n"
                + ");";

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.execute();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private void loadPortfolioData() {
        portfolioData.clear();
        String sql = "SELECT id, user_id, ticker, investment_date, investment_price, category FROM stock_portfolio WHERE user_id = ?";
        int userId = AuthenticationService.getInstance().getCurrentUserId();

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                // Simulate current value (in real app, fetch from API)
                double investmentPrice = rs.getDouble("investment_price");
                double currentValue = investmentPrice * (1 + (Math.random() * 0.3 - 0.1)); // Random ±10%
                
                String category = rs.getString("category");
                if (category == null || category.isEmpty()) {
                    category = "Personal";
                }

                portfolioData.add(new Stock(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("ticker"),
                        LocalDate.parse(rs.getString("investment_date")),
                        investmentPrice,
                        currentValue,
                        category));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private void updateSummary() {
        double totalInvested = 0;
        double totalCurrent = 0;

        for (Stock stock : portfolioData) {
            totalInvested += stock.getInvestmentPrice();
            totalCurrent += stock.getCurrentValue();
        }

        double totalProfit = totalCurrent - totalInvested;

        totalInvestedLabel.setText(String.format("$%.2f", totalInvested));
        currentValueLabel.setText(String.format("$%.2f", totalCurrent));
        totalProfitLabel.setText(String.format("$%.2f", totalProfit));

        // Color code profit label
        if (totalProfit > 0) {
            totalProfitLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-size: 22px; -fx-font-weight: bold;");
        } else if (totalProfit < 0) {
            totalProfitLabel.setStyle("-fx-text-fill: #FF5555; -fx-font-size: 22px; -fx-font-weight: bold;");
        } else {
            totalProfitLabel.setStyle("-fx-text-fill: #FFAA00; -fx-font-size: 22px; -fx-font-weight: bold;");
        }
    }

    private void loadPortfolioPieChart() {
        Map<String, Double> investmentByTicker = new HashMap<>();

        for (Stock stock : portfolioData) {
            investmentByTicker.put(stock.getTicker(), stock.getCurrentValue());
        }

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        if (investmentByTicker.isEmpty()) {
            // Placeholder data
            pieChartData.add(new PieChart.Data("AAPL", 5000));
            pieChartData.add(new PieChart.Data("GOOGL", 3500));
            pieChartData.add(new PieChart.Data("MSFT", 4200));
            pieChartData.add(new PieChart.Data("AMZN", 2800));
            portfolioPieChart.setTitle("Portfolio Distribution (Sample)");
        } else {
            for (Map.Entry<String, Double> entry : investmentByTicker.entrySet()) {
                pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
            portfolioPieChart.setTitle("Portfolio Distribution");
        }

        portfolioPieChart.setData(pieChartData);
        portfolioPieChart.setLegendVisible(true);
    }

    @FXML
    private void handleAddStock() {
        try {
            String ticker = tickerField.getText().toUpperCase();
            String category = categoryComboBox.getValue();
            LocalDate investmentDate = investmentDatePicker.getValue();
            double investmentPrice = Double.parseDouble(investmentPriceField.getText());
            int userId = AuthenticationService.getInstance().getCurrentUserId();

            if (ticker.isEmpty() || category == null || investmentDate == null) {
                errorMessageLabel.setText("Please fill in all fields!");
                return;
            }

            String sql = "INSERT INTO stock_portfolio(user_id, ticker, investment_date, investment_price, category) VALUES(?,?,?,?,?)";

            try (Connection conn = DatabaseService.getInstance().getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, ticker);
                pstmt.setString(3, investmentDate.toString());
                pstmt.setDouble(4, investmentPrice);
                pstmt.setString(5, category);
                pstmt.executeUpdate();

                // Reload data
                loadPortfolioData();
                updateSummary();
                loadPortfolioPieChart();
                App.getMainWindowController().updateHoldingValue();

                // Clear input fields
                clearInputFields();
                errorMessageLabel.setText("");

            } catch (SQLException e) {
                errorMessageLabel.setText("Error adding stock: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            errorMessageLabel.setText("Please enter a valid price!");
        }
    }

    private void clearInputFields() {
        tickerField.clear();
        categoryComboBox.setValue(null);
        investmentDatePicker.setValue(null);
        investmentPriceField.clear();
    }
}