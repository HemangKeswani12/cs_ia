package com.financetracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

public class DashboardController {

    @FXML
    private PieChart spendingPieChart;
    @FXML
    private LineChart<String, Number> balanceOverTimeChart;
    @FXML
    private TableView<Transaction> transactionsTable;
    @FXML
    private TableColumn<Transaction, LocalDate> dateColumn;
    @FXML
    private TableColumn<Transaction, String> typeColumn;
    @FXML
    private TableColumn<Transaction, String> categoryColumn;
    @FXML
    private TableColumn<Transaction, Double> amountColumn;
    @FXML
    private TableColumn<Transaction, String> descriptionColumn;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> filterTypeComboBox;
    @FXML
    private ComboBox<String> filterCategoryComboBox;
    @FXML
    private ComboBox<String> sortComboBox;
    @FXML
    private Label totalIncomeLabel;
    @FXML
    private Label totalExpenseLabel;
    @FXML
    private Label netValueLabel;

    // Transaction input fields
    @FXML
    private DatePicker datePicker;
    @FXML
    private ComboBox<String> typeComboBox;
    @FXML
    private ComboBox<String> categoryComboBox;
    @FXML
    private TextField amountField;
    @FXML
    private TextField descriptionField;
    @FXML
    private CheckBox recurringCheckBox;
    @FXML
    private ComboBox<String> recurringFrequencyComboBox;
    @FXML
    private ComboBox<String> moodComboBox;

    private final ObservableList<Transaction> masterTransactionData = FXCollections.observableArrayList();
    private FilteredList<Transaction> filteredTransactionData;

    @FXML
    public void initialize() {
        try {
            // Initialize transaction input fields
            if (typeComboBox != null) {
                typeComboBox.setItems(FXCollections.observableArrayList("Income", "Expense"));
            }
            if (moodComboBox != null) {
                moodComboBox.setItems(FXCollections.observableArrayList("Happy", "Sad", "Neutral", "Excited", "Anxious", "Regretful"));
            }
            if (recurringFrequencyComboBox != null) {
                recurringFrequencyComboBox.setItems(FXCollections.observableArrayList("Daily", "Weekly", "Biweekly", "Monthly", "Yearly"));
            }
            
            // Load categories
            loadCategories();

            // Enable/disable recurring frequency based on checkbox
            if (recurringCheckBox != null && recurringFrequencyComboBox != null) {
                recurringCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    recurringFrequencyComboBox.setDisable(!newVal);
                });
            }

            setupTransactionsTable();
            loadTransactionData();
            loadSpendingPieChart();
            loadBalanceOverTimeChart();
            updateSummaryLabels();
        } catch (Exception e) {
            System.err.println("Error initializing dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupTransactionsTable() {
        // Set up the columns
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Format amount column to show currency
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

        // Initialize FilteredList
        filteredTransactionData = new FilteredList<>(masterTransactionData, p -> true);

        // Set the items in the table
        SortedList<Transaction> sortedData = new SortedList<>(filteredTransactionData);
        sortedData.comparatorProperty().bind(transactionsTable.comparatorProperty());
        transactionsTable.setItems(sortedData);

        // Set placeholder
        transactionsTable.setPlaceholder(new Label("No transactions yet. Add your first transaction to get started!"));

        // Setup filters
        filterTypeComboBox.setItems(FXCollections.observableArrayList("All", "Income", "Expense"));
        filterTypeComboBox.setValue("All");
        filterTypeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        filterCategoryComboBox.setItems(FXCollections.observableArrayList("All", "Personal", "Work", "Household", "Entertainment", "Food", "Transport", "Utilities", "Healthcare", "Education", "Investment", "Salary", "Freelance"));
        filterCategoryComboBox.setValue("All");
        filterCategoryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        sortComboBox.setItems(FXCollections.observableArrayList("Date (Newest First)", "Date (Oldest First)", "Amount (High to Low)", "Amount (Low to High)"));
        sortComboBox.setValue("Date (Newest First)");
        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }

    private void loadTransactionData() {
        masterTransactionData.clear();
        String sql = "SELECT id, user_id, type, amount, category, description, date, recurring, recurring_frequency, mood FROM transactions WHERE user_id = ?";
        int userId = AuthenticationService.getInstance().getCurrentUserId();

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                masterTransactionData.add(new Transaction(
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
            applyFilters();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private void applyFilters() {
        String searchText = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
        String filterType = filterTypeComboBox.getValue();
        String filterCategory = filterCategoryComboBox.getValue();
        String sortOrder = sortComboBox.getValue();

        filteredTransactionData.setPredicate(transaction -> {
            boolean matchesSearch = true;
            if (!searchText.isEmpty()) {
                matchesSearch = transaction.getDescription().toLowerCase().contains(searchText) ||
                                transaction.getCategory().toLowerCase().contains(searchText) ||
                                transaction.getType().toLowerCase().contains(searchText) ||
                                String.valueOf(transaction.getAmount()).contains(searchText);
            }

            boolean matchesType = true;
            if (filterType != null && !filterType.equals("All")) {
                matchesType = transaction.getType().equals(filterType);
            }

            boolean matchesCategory = true;
            if (filterCategory != null && !filterCategory.equals("All")) {
                matchesCategory = transaction.getCategory().equals(filterCategory);
            }

            return matchesSearch && matchesType && matchesCategory;
        });

        if (sortOrder != null && transactionsTable != null) {
            transactionsTable.getSortOrder().clear();
            switch (sortOrder) {
                case "Date (Newest First)":
                    dateColumn.setSortType(TableColumn.SortType.DESCENDING);
                    transactionsTable.getSortOrder().add(dateColumn);
                    break;
                case "Date (Oldest First)":
                    dateColumn.setSortType(TableColumn.SortType.ASCENDING);
                    transactionsTable.getSortOrder().add(dateColumn);
                    break;
                case "Amount (High to Low)":
                    amountColumn.setSortType(TableColumn.SortType.DESCENDING);
                    transactionsTable.getSortOrder().add(amountColumn);
                    break;
                case "Amount (Low to High)":
                    amountColumn.setSortType(TableColumn.SortType.ASCENDING);
                    transactionsTable.getSortOrder().add(amountColumn);
                    break;
            }
            transactionsTable.sort();
        }
        updateSummaryLabels();
    }

    private void loadSpendingPieChart() {
        Map<String, Double> spendingByCategory = new HashMap<>();
        String sql = "SELECT category, SUM(amount) as total_amount FROM transactions WHERE user_id = ? AND type = 'Expense' GROUP BY category";
        int userId = AuthenticationService.getInstance().getCurrentUserId();

        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                spendingByCategory.put(rs.getString("category"), rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        if (spendingByCategory.isEmpty()) {
            // Add placeholder data
            pieChartData.add(new PieChart.Data("Personal", 300));
            pieChartData.add(new PieChart.Data("Food", 250));
            pieChartData.add(new PieChart.Data("Transport", 150));
            pieChartData.add(new PieChart.Data("Entertainment", 100));
            spendingPieChart.setTitle("Spending by Category (Sample Data)");
        } else {
        for (Map.Entry<String, Double> entry : spendingByCategory.entrySet()) {
            pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
            spendingPieChart.setTitle("Spending by Category");
        }

        spendingPieChart.setData(pieChartData);
        spendingPieChart.setLegendVisible(true);
    }

    private void loadBalanceOverTimeChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Balance Over Time");

        // Get transactions sorted by date
        List<Transaction> transactions = new ArrayList<>(masterTransactionData);
        transactions.sort(Comparator.comparing(Transaction::getDate));

        double cumulativeBalance = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");

        if (transactions.isEmpty()) {
            // Add placeholder data
            LocalDate startDate = LocalDate.now().minusMonths(3);
            for (int i = 0; i <= 12; i++) {
                LocalDate date = startDate.plusWeeks(i);
                double value = 1000 + (i * 150) + (Math.random() * 200 - 100);
                series.getData().add(new XYChart.Data<>(date.format(formatter), value));
            }
        } else {
            Map<LocalDate, Double> dailyBalances = new TreeMap<>();
            
            for (Transaction t : transactions) {
                if (t.getType().equals("Income")) {
                    cumulativeBalance += t.getAmount();
                } else {
                    cumulativeBalance -= t.getAmount();
                }
                dailyBalances.put(t.getDate(), cumulativeBalance);
            }

            for (Map.Entry<LocalDate, Double> entry : dailyBalances.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey().format(formatter), entry.getValue()));
            }
        }

        balanceOverTimeChart.getData().clear();
        balanceOverTimeChart.getData().add(series);
        balanceOverTimeChart.setCreateSymbols(true);
        balanceOverTimeChart.setLegendVisible(false);
    }

    private void updateSummaryLabels() {
        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction transaction : filteredTransactionData) {
            if (transaction.getType().equals("Income")) {
                totalIncome += transaction.getAmount();
            } else {
                totalExpense += transaction.getAmount();
            }
        }

        totalIncomeLabel.setText(String.format("$%.2f", totalIncome));
        totalExpenseLabel.setText(String.format("$%.2f", totalExpense));
        netValueLabel.setText(String.format("$%.2f", totalIncome - totalExpense));
    }

    public void refreshData() {
        loadTransactionData();
        loadSpendingPieChart();
        loadBalanceOverTimeChart();
        updateSummaryLabels();
    }

    private void loadCategories() {
        if (categoryComboBox == null) return;
        
        ObservableList<String> categories = FXCollections.observableArrayList(
            "Personal", "Work", "Household", "Entertainment", "Food", 
            "Transport", "Utilities", "Healthcare", "Education", "Investment",
            "Salary", "Freelance", "Shopping", "Travel", "Other"
        );

        // Load custom categories from database
        int userId = AuthenticationService.getInstance().getCurrentUserId();
        String sql = "SELECT category_name FROM custom_categories WHERE user_id = ?";
        
        try (Connection conn = DatabaseService.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        categoryComboBox.setItems(categories);
        filterCategoryComboBox.setItems(FXCollections.observableArrayList("All"));
        filterCategoryComboBox.getItems().addAll(categories);
    }

    @FXML
    private void handleAddCustomCategory() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Custom Category");
        dialog.setHeaderText("Create a new category");
        dialog.setContentText("Category name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(categoryName -> {
            if (!categoryName.trim().isEmpty()) {
                int userId = AuthenticationService.getInstance().getCurrentUserId();
                String sql = "INSERT INTO custom_categories(user_id, category_name) VALUES(?,?)";
                
                try (Connection conn = DatabaseService.getInstance().getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, categoryName.trim());
                    pstmt.executeUpdate();
                    
                    loadCategories(); // Reload categories
                    showAlert("Success", "Category added successfully!", Alert.AlertType.INFORMATION);
                } catch (SQLException e) {
                    if (e.getMessage().contains("UNIQUE constraint")) {
                        showAlert("Error", "Category already exists!", Alert.AlertType.ERROR);
                    } else {
                        showAlert("Error", "Failed to add category: " + e.getMessage(), Alert.AlertType.ERROR);
                    }
                }
            }
        });
    }

    @FXML
    private void handleAddTransaction() {
        try {
            LocalDate date = datePicker.getValue();
            String type = typeComboBox.getValue();
            String category = categoryComboBox.getValue();
            double amount = Double.parseDouble(amountField.getText());
            String description = descriptionField.getText();
            boolean recurring = recurringCheckBox.isSelected();
            String recurringFrequency = recurring ? recurringFrequencyComboBox.getValue() : null;
            String mood = moodComboBox.getValue();
            int userId = AuthenticationService.getInstance().getCurrentUserId();

            if (date == null || type == null || category == null || description.isEmpty()) {
                showAlert("Validation Error", "Please fill in all required fields!", Alert.AlertType.WARNING);
                return;
            }

            if (recurring && recurringFrequency == null) {
                showAlert("Validation Error", "Please select a frequency for recurring transaction!", Alert.AlertType.WARNING);
                return;
            }

            String sql = "INSERT INTO transactions(user_id, type, amount, category, description, date, recurring, recurring_frequency, mood) VALUES(?,?,?,?,?,?,?,?,?)";

            try (Connection conn = DatabaseService.getInstance().getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, type);
                pstmt.setDouble(3, amount);
                pstmt.setString(4, category);
                pstmt.setString(5, description);
                pstmt.setString(6, date.toString());
                pstmt.setBoolean(7, recurring);
                pstmt.setString(8, recurringFrequency);
                pstmt.setString(9, mood);
                pstmt.executeUpdate();

                // Refresh displays
                refreshData();
                clearInputFields();
                showAlert("Success", "Transaction added successfully!", Alert.AlertType.INFORMATION);

            } catch (SQLException e) {
                showAlert("Error", "Failed to add transaction: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid amount!", Alert.AlertType.WARNING);
        }
    }

    private void clearInputFields() {
        if (datePicker != null) datePicker.setValue(null);
        if (typeComboBox != null) typeComboBox.setValue(null);
        if (categoryComboBox != null) categoryComboBox.setValue(null);
        if (amountField != null) amountField.clear();
        if (descriptionField != null) descriptionField.clear();
        if (recurringCheckBox != null) recurringCheckBox.setSelected(false);
        if (recurringFrequencyComboBox != null) recurringFrequencyComboBox.setValue(null);
        if (moodComboBox != null) moodComboBox.setValue(null);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}