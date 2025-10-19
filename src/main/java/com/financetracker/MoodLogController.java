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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MoodLogController {

    @FXML
    private PieChart moodPieChart;
    @FXML
    private TableView<Transaction> moodLogTable;
    @FXML
    private TableColumn<Transaction, LocalDate> dateColumn;
    @FXML
    private TableColumn<Transaction, String> descriptionColumn;
    @FXML
    private TableColumn<Transaction, Double> amountColumn;
    @FXML
    private TableColumn<Transaction, String> moodColumn;
    @FXML
    private TableColumn<Transaction, String> categoryColumn;
    @FXML
    private Label totalTransactionsLabel;
    @FXML
    private Label dominantMoodLabel;
    @FXML
    private Label avgAmountLabel;

    private final ObservableList<Transaction> moodLogData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set up the columns in the table
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        moodColumn.setCellValueFactory(new PropertyValueFactory<>("mood"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        // Format amount column
        amountColumn.setCellFactory(col -> new TableCell<Transaction, Double>() {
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

        // Color code mood column
        moodColumn.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override
            protected void updateItem(String mood, boolean empty) {
                super.updateItem(mood, empty);
                if (empty || mood == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(mood);
                    switch (mood.toLowerCase()) {
                        case "happy":
                        case "excited":
                            setStyle("-fx-text-fill: #00FF00; -fx-font-weight: bold;");
                            break;
                        case "sad":
                        case "regretful":
                        case "anxious":
                            setStyle("-fx-text-fill: #FF5555; -fx-font-weight: bold;");
                            break;
                        case "neutral":
                            setStyle("-fx-text-fill: #FFAA00; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-text-fill: #FFFFFF;");
                    }
                }
            }
        });

        // Set placeholder
        moodLogTable.setPlaceholder(new Label("No mood-tracked transactions yet. Start adding moods to your transactions!"));

        // Load data
        loadMoodLogData();
        loadMoodPieChart();
        updateStatistics();

        // Set the items in the table
        moodLogTable.setItems(moodLogData);
    }

    private void loadMoodLogData() {
        moodLogData.clear();
        String sql = "SELECT id, user_id, type, amount, category, description, date, recurring, recurring_frequency, mood FROM transactions WHERE user_id = ? AND mood IS NOT NULL AND mood != ''";
        int userId = AuthenticationService.getInstance().getCurrentUserId();

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                moodLogData.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getString("description"),
                        LocalDate.parse(rs.getString("date")),
                        rs.getBoolean("recurring"),
                        rs.getString("recurring_frequency"),
                        rs.getString("mood")));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private void loadMoodPieChart() {
        Map<String, Integer> moodCounts = new HashMap<>();
        
        for (Transaction t : moodLogData) {
            String mood = t.getMood();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
        }

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        if (moodCounts.isEmpty()) {
            // Placeholder data
            pieChartData.add(new PieChart.Data("Happy", 15));
            pieChartData.add(new PieChart.Data("Neutral", 10));
            pieChartData.add(new PieChart.Data("Anxious", 5));
            pieChartData.add(new PieChart.Data("Excited", 8));
            moodPieChart.setTitle("Mood Distribution (Sample Data)");
        } else {
            for (Map.Entry<String, Integer> entry : moodCounts.entrySet()) {
                pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
            moodPieChart.setTitle("Mood Distribution");
        }

        moodPieChart.setData(pieChartData);
        moodPieChart.setLegendVisible(true);
    }

    private void updateStatistics() {
        if (moodLogData.isEmpty()) {
            totalTransactionsLabel.setText("Total Tracked: 0 (Sample data shown)");
            dominantMoodLabel.setText("Most Common: Happy (Sample)");
            avgAmountLabel.setText("Average Amount: $45.50 (Sample)");
            return;
        }

        totalTransactionsLabel.setText("Total Tracked: " + moodLogData.size());

        // Find dominant mood
        Map<String, Integer> moodCounts = new HashMap<>();
        double totalAmount = 0;
        
        for (Transaction t : moodLogData) {
            String mood = t.getMood();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
            totalAmount += t.getAmount();
        }

        String dominantMood = moodCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        dominantMoodLabel.setText("Most Common: " + dominantMood);
        avgAmountLabel.setText(String.format("Average Amount: $%.2f", totalAmount / moodLogData.size()));
    }
}