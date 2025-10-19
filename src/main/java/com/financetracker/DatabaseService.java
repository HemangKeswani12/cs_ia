package com.financetracker;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseService {

    private static DatabaseService instance;
    private static final String DB_URL = "jdbc:sqlite:financetracker.db";

    private DatabaseService() {
        // Private constructor to enforce Singleton pattern
    }

    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
            instance.initializeDatabase();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create users table
            String createUserTableSQL = "CREATE TABLE IF NOT EXISTS users (\n" +
                                        "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                                        "    username TEXT NOT NULL UNIQUE,\n" +
                                        "    password_hash TEXT NOT NULL\n" +
                                        ");";
            stmt.execute(createUserTableSQL);
            
            // Migrate existing database (add new columns if they don't exist)
            migrateDatabase(conn);

            // Create transactions table with enhanced fields
            String createTransactionsTableSQL = "CREATE TABLE IF NOT EXISTS transactions (\n" +
                                                "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                                                "    user_id INTEGER NOT NULL,\n" +
                                                "    type TEXT NOT NULL,\n" +
                                                "    amount REAL NOT NULL,\n" +
                                                "    category TEXT,\n" +
                                                "    description TEXT,\n" +
                                                "    date TEXT NOT NULL,\n" +
                                                "    recurring INTEGER DEFAULT 0,\n" +
                                                "    recurring_frequency TEXT,\n" +
                                                "    mood TEXT,\n" +
                                                "    FOREIGN KEY (user_id) REFERENCES users(id)\n" +
                                                ");";
            stmt.execute(createTransactionsTableSQL);

            // Create custom categories table
            String createCategoriesTableSQL = "CREATE TABLE IF NOT EXISTS custom_categories (\n" +
                                             "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                                             "    user_id INTEGER NOT NULL,\n" +
                                             "    category_name TEXT NOT NULL,\n" +
                                             "    FOREIGN KEY (user_id) REFERENCES users(id),\n" +
                                             "    UNIQUE(user_id, category_name)\n" +
                                             ");";
            stmt.execute(createCategoriesTableSQL);

            // Create stock portfolio table
            String createStockTableSQL = "CREATE TABLE IF NOT EXISTS stock_portfolio (\n" +
                                        "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                                        "    user_id INTEGER NOT NULL,\n" +
                                        "    ticker TEXT NOT NULL,\n" +
                                        "    investment_date TEXT NOT NULL,\n" +
                                        "    investment_price REAL NOT NULL,\n" +
                                        "    category TEXT,\n" +
                                        "    FOREIGN KEY (user_id) REFERENCES users(id)\n" +
                                        ");";
            stmt.execute(createStockTableSQL);

            // Create bank holdings table
            String createBankHoldingsTableSQL = "CREATE TABLE IF NOT EXISTS bank_holdings (\n" +
                                               "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                                               "    user_id INTEGER NOT NULL,\n" +
                                               "    account_type TEXT NOT NULL,\n" +
                                               "    principal REAL NOT NULL,\n" +
                                               "    interest_rate REAL NOT NULL,\n" +
                                               "    start_date TEXT NOT NULL,\n" +
                                               "    FOREIGN KEY (user_id) REFERENCES users(id)\n" +
                                               ");";
            stmt.execute(createBankHoldingsTableSQL);

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    private void migrateDatabase(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Check if transactions table exists and add missing columns
            try {
                // Try to add recurring column (will fail silently if it exists)
                stmt.execute("ALTER TABLE transactions ADD COLUMN recurring INTEGER DEFAULT 0");
                System.out.println("Added 'recurring' column to transactions table");
            } catch (SQLException e) {
                // Column already exists, ignore
            }
            
            try {
                // Try to add recurring_frequency column
                stmt.execute("ALTER TABLE transactions ADD COLUMN recurring_frequency TEXT");
                System.out.println("Added 'recurring_frequency' column to transactions table");
            } catch (SQLException e) {
                // Column already exists, ignore
            }
            
            try {
                // Try to add mood column
                stmt.execute("ALTER TABLE transactions ADD COLUMN mood TEXT");
                System.out.println("Added 'mood' column to transactions table");
            } catch (SQLException e) {
                // Column already exists, ignore
            }
            
            try {
                // Try to add category column to stock_portfolio
                stmt.execute("ALTER TABLE stock_portfolio ADD COLUMN category TEXT");
                System.out.println("Added 'category' column to stock_portfolio table");
            } catch (SQLException e) {
                // Column already exists, ignore
            }
            
        } catch (SQLException e) {
            System.err.println("Error during database migration: " + e.getMessage());
        }
    }
}
