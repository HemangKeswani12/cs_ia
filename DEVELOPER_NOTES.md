# Developer Notes - FinanceTracker

## 🏗️ Architecture Overview

### Design Pattern
- **MVC (Model-View-Controller)**: JavaFX FXML-based architecture
- **Singleton Services**: Database and Authentication services
- **Observer Pattern**: JavaFX properties for reactive UI updates

### Project Structure
```
src/main/
├── java/com/financetracker/
│   ├── App.java                          # Main application class
│   ├── Launcher.java                     # Entry point
│   ├── AuthenticationService.java        # User auth (Singleton)
│   ├── DatabaseService.java              # SQLite operations (Singleton)
│   ├── MainWindowController.java         # Main window logic
│   ├── DashboardController.java          # Dashboard/Transactions
│   ├── StockPortfolioController.java     # Stock management
│   ├── NewsController.java               # News feed
│   ├── ProjectionsController.java        # Financial forecasting
│   ├── MoodLogController.java            # Mood tracking
│   ├── BankHoldingsController.java       # Bank accounts
│   ├── SettingsController.java           # Settings page
│   ├── LoginController.java              # Login/Register
│   ├── Transaction.java                  # Transaction model
│   └── Stock.java                        # Stock model
└── resources/com/financetracker/
    ├── *.fxml                            # View definitions
    └── style.css                         # Global styles
```

---

## 🗄️ Database Schema

### SQLite Database: `financetracker.db`

#### users
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL
);
```

#### transactions
```sql
CREATE TABLE transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    type TEXT NOT NULL,                    -- 'Income' or 'Expense'
    amount REAL NOT NULL,
    category TEXT,
    description TEXT,
    date TEXT NOT NULL,                    -- ISO format: YYYY-MM-DD
    recurring INTEGER DEFAULT 0,           -- Boolean
    recurring_frequency TEXT,              -- 'Daily', 'Weekly', etc.
    mood TEXT,                            -- Optional mood tracking
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### custom_categories
```sql
CREATE TABLE custom_categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    category_name TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE(user_id, category_name)
);
```

#### stock_portfolio
```sql
CREATE TABLE stock_portfolio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    ticker TEXT NOT NULL,
    investment_date TEXT NOT NULL,
    investment_price REAL NOT NULL,
    category TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### bank_holdings
```sql
CREATE TABLE bank_holdings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    account_type TEXT NOT NULL,
    principal REAL NOT NULL,
    interest_rate REAL NOT NULL,
    start_date TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 🔐 Security Implementation

### Password Hashing
- **Library**: jBCrypt 0.4.3
- **Method**: BCrypt with automatic salt generation
- **Cost Factor**: Default (10 rounds)

```java
// Registration
String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

// Login verification
BCrypt.checkpw(password, storedHash)
```

### User Session
- Current user ID and username stored in `AuthenticationService`
- Reset on logout
- All queries filter by `user_id`

---

## 📊 Key Features Implementation

### Recurring Transactions
**Processing Logic** (`MainWindowController.processRecurringTransactions()`):
1. Load all recurring transactions for user
2. For each transaction:
   - Calculate next occurrence date
   - While next date ≤ today:
     - Check if transaction already exists (avoid duplicates)
     - Create new transaction
     - Calculate next occurrence
3. Runs automatically on app initialization

### Holdings Calculation
**Components**:
1. **Cash**: Total Income - Total Expenses
2. **Stocks**: Sum of investment prices (or current values from API)
3. **Bank**: Principal + Simple Interest based on time elapsed

**Formula**:
```
Holdings = (Income - Expenses) + Σ(StockValues) + Σ(BankValues)
BankValue = Principal × (1 + rate × years)
```

### Projections Algorithm
**Multi-scenario forecasting**:
```
For each month t:
    Balance[t] = Balance[t-1] + Monthly Savings
    Balance[t] = Balance[t] × (1 + MonthlyReturn)

where:
    Monthly Savings = Income - Expenses
    Monthly Return = (1 + AnnualReturn)^(1/12) - 1
```

---

## 🎨 UI/UX Design System

### Color Palette
```css
Primary Background: #121212
Secondary Background: #1a1a1a, #1e1e1e, #212121
Primary Accent: #00FF00 (Neon Green)
Secondary Accent: #55AAFF (Light Blue)
Warning: #FF5555 (Red)
Info: #FFAA00 (Orange)
Text Primary: #FFFFFF
Text Secondary: #AAAAAA
```

### Typography Scale
```
Headings: 28px (h1), 22px (h2), 18px (h3), 16px (h4)
Body: 14-15px
Captions: 12-13px
```

### Spacing System
```
Tight: 5px
Normal: 10px
Comfortable: 15px
Spacious: 20px
Extra: 25-30px
```

---

## 🔌 External APIs

### NewsAPI.org
**Endpoint**: `https://newsapi.org/v2/everything`

**Parameters**:
- `q`: finance OR stock OR market
- `language`: en
- `sortBy`: publishedAt
- `from`: ISO date (for recency filter)
- `apiKey`: User's API key

**Rate Limits** (Free Tier):
- 100 requests per day
- No commercial use

**Implementation**:
- OkHttp3 for HTTP requests
- Gson for JSON parsing
- Background thread for non-blocking
- Graceful fallback to placeholder news

---

## 🧪 Testing Considerations

### Manual Testing Checklist
- [ ] User registration and login
- [ ] Add income and expense transactions
- [ ] Create custom categories
- [ ] Set up recurring transactions
- [ ] Add stock portfolio entries
- [ ] Add bank holdings
- [ ] View all charts and visualizations
- [ ] Filter and sort transactions
- [ ] Generate projections
- [ ] Fetch live news (with API key)
- [ ] Logout and login again

### Edge Cases Handled
- Empty data states (placeholder data shown)
- Invalid input (validation with alerts)
- Duplicate recurring transactions (checked and prevented)
- Null values in optional fields
- Division by zero in calculations
- API failures (graceful degradation)

---

## 🚀 Build and Deployment

### Maven Configuration
```xml
Java Version: 17
JavaFX Version: 21
Build Tool: Maven 3.6+
Packaging: Executable JAR with Maven Shade Plugin
```

### Build Commands
```bash
# Compile only
mvn compile

# Package with dependencies
mvn clean package

# Run directly
mvn exec:java -Dexec.mainClass="com.financetracker.Launcher"
```

### Distribution
- Executable JAR: `target/FinanceTracker-1.0.0.jar`
- Database: `financetracker.db` (created on first run)
- No external configuration files needed

---

## 📦 Dependencies

### Core
- **JavaFX**: UI framework
- **SQLite JDBC**: Database driver
- **jBCrypt**: Password hashing

### Networking
- **OkHttp**: HTTP client
- **Gson**: JSON parsing

### Build
- **Maven Compiler Plugin**: Java compilation
- **Maven Shade Plugin**: Fat JAR creation

---

## 🐛 Known Issues and Limitations

### Current Limitations
1. **Stock Prices**: Using simulated values (random ±10%)
   - **Solution**: Integrate Alpha Vantage or Yahoo Finance API

2. **News API Key**: Hardcoded in source
   - **Solution**: Move to config file or environment variable

3. **Single Currency**: USD only
   - **Solution**: Add currency preference and conversion rates

4. **No Data Export**: Can't export to CSV/PDF
   - **Solution**: Implement export functionality

5. **No Backup**: Manual database file backup only
   - **Solution**: Add automated backup feature

### Minor Issues
- Some warnings in Maven build (cosmetic only)
- Chart animations could be smoother
- No mobile companion app

---

## 🔄 Future Enhancement Roadmap

### Phase 1 (Short-term)
- [ ] Real-time stock prices (Alpha Vantage API)
- [ ] Config file for API keys
- [ ] Data export (CSV format)
- [ ] Budget planning module
- [ ] Bill reminders

### Phase 2 (Medium-term)
- [ ] Multiple currencies with live exchange rates
- [ ] Receipt scanning (OCR)
- [ ] Advanced analytics and insights
- [ ] Tax preparation assistance
- [ ] Cloud backup/sync

### Phase 3 (Long-term)
- [ ] Mobile app (React Native or Flutter)
- [ ] Web dashboard
- [ ] AI-powered spending insights
- [ ] Investment recommendations
- [ ] Multi-user support for families

---

## 💡 Code Patterns and Best Practices

### Database Access
```java
// Always use try-with-resources
try (Connection conn = DatabaseService.getInstance().getConnection();
     PreparedStatement pstmt = conn.prepareStatement(sql)) {
    // Use prepared statements to prevent SQL injection
    pstmt.setInt(1, userId);
    ResultSet rs = pstmt.executeQuery();
    // Process results
}
```

### JavaFX Properties
```java
// Use properties for table binding
private final StringProperty ticker = new SimpleStringProperty();
public StringProperty tickerProperty() { return ticker; }
public String getTicker() { return ticker.get(); }
```

### Error Handling
```java
// Show user-friendly alerts
private void showAlert(String title, String message, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setContentText(message);
    alert.showAndWait();
}
```

### Chart Updates
```java
// Clear and repopulate data
chart.getData().clear();
XYChart.Series<String, Number> series = new XYChart.Series<>();
// Add data points
chart.getData().add(series);
```

---

## 📚 Learning Resources

### JavaFX
- [Official JavaFX Documentation](https://openjfx.io/)
- [JavaFX Tutorial](https://docs.oracle.com/javafx/2/)

### SQLite
- [SQLite Documentation](https://www.sqlite.org/docs.html)
- [JDBC Tutorial](https://docs.oracle.com/javase/tutorial/jdbc/)

### APIs
- [NewsAPI Documentation](https://newsapi.org/docs)
- [Alpha Vantage (Stocks)](https://www.alphavantage.co/documentation/)

---

## 🤝 Contributing Guidelines

### Code Style
- Use meaningful variable names
- Comment complex logic
- Keep methods under 50 lines
- Follow MVC pattern
- Update documentation

### Commit Messages
```
Format: [Type] Brief description

Types:
- [Feature] New functionality
- [Fix] Bug fixes
- [Refactor] Code improvements
- [Docs] Documentation updates
- [Style] UI/CSS changes
```

### Pull Request Process
1. Fork the repository
2. Create feature branch
3. Make changes with tests
4. Update documentation
5. Submit pull request

---

## 📞 Support and Contact

For technical questions:
- Check existing documentation
- Review code comments
- Test with sample data
- Open GitHub issue if needed

---

**Happy Coding! 🚀**
