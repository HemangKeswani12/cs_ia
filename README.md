# FinanceTracker - Personal Finance Management Application

A comprehensive desktop application for managing your personal finances, built with JavaFX.

## 🌟 Features

### 📊 Dashboard & Transactions (Merged View)
- **Unified Interface**: View both your spending analysis and transaction history in one place
- **Summary Cards**: Quick overview of total income, expenses, and net balance
- **Spending Pie Chart**: Visual breakdown of expenses by category
- **Balance Over Time**: Line chart showing your financial growth
- **Advanced Filtering**: Filter by type, category, and search transactions
- **Flexible Sorting**: Sort by date or amount

### 💼 Stock Portfolio Management
- **Track Investments**: Monitor your stock investments with categories
- **Visual Distribution**: Pie chart showing portfolio allocation
- **Performance Metrics**: View ROI, profit/loss for each holding
- **Category Organization**: Classify investments (Personal, Work, Investment, Retirement, etc.)
- **Summary Dashboard**: Total invested, current value, and total profit/loss

### 📰 Live Financial News Feed
- **Real-time Updates**: Fetch latest financial news from NewsAPI
- **Recency Filters**: View news from last hour, 6 hours, 24 hours, week, or month
- **Clickable Links**: Open full articles in your browser
- **Source Attribution**: See which outlet published each article
- **Placeholder Mode**: Sample news displayed when API key is not configured

### 📈 Holdings Projections
- **Future Forecasting**: Project your wealth over time (6 months to 10 years)
- **Multiple Scenarios**: See conservative, moderate, and aggressive growth projections
- **Customizable Parameters**: Set monthly income, savings rate, and expected returns
- **Current Statistics**: View average monthly income and expenses
- **Interactive Chart**: Visual representation of projected growth

### 😊 Mood Log
- **Emotional Tracking**: Log your mood with each transaction
- **Mood Analytics**: Pie chart showing distribution of moods
- **Statistics Dashboard**: See most common mood and average transaction amounts
- **Color-Coded Display**: Visual indicators for different moods
- **Transaction History**: View all mood-tracked transactions

### 🏦 Bank Holdings
- **Account Management**: Track savings accounts, fixed deposits, CDs, and more
- **Interest Calculation**: Automatic computation of current value with interest
- **Visual Comparison**: Bar chart comparing principal vs current values
- **Interest Calculators**: Built-in simple and compound interest calculators
- **Multiple Account Types**: Support for various banking products

### 🎯 Smart Features

#### 📋 Transaction Management
- **Custom Categories**: Create your own expense/income categories
- **Predefined Categories**: 15+ common categories available
- **Recurring Transactions**: Set up daily, weekly, monthly, or yearly recurring transactions
- **Automatic Processing**: System automatically generates recurring transactions
- **Mood Tracking**: Optional mood logging for each transaction

#### 💹 Holdings Display (Bottom Bar)
- **Real-time Value**: Continuously updated total holdings
- **Mini Pie Chart**: Quick view of asset allocation (Cash, Stocks, Bank)
- **7-Day Trend**: Line chart showing balance over the last week
- **Permanent Display**: Always visible at the bottom of the main window

#### 🎨 Modern UI
- **Dark Theme**: Eye-friendly dark color scheme with neon green accents
- **Larger Text**: Improved readability with 14-16px font sizes
- **Dynamic Menu**: Emoji-enhanced navigation with hover effects
- **Responsive Design**: Adaptive layout that works at different screen sizes
- **Smooth Transitions**: Fade effects between views

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd FinanceTracker
   ```

2. **Build the project**
   ```bash
   mvn clean package
   ```

3. **Run the application**
   ```bash
   java -jar target/FinanceTracker-1.0.0.jar
   ```

   Or use Maven:
   ```bash
   mvn javafx:run
   ```

### First Time Setup

1. **Create an Account**: Launch the app and register with a username and password
2. **Login**: Use your credentials to access the main application
3. **Welcome Screen**: You'll see a personalized greeting with your username
4. **Add Your First Transaction**: Use the right sidebar to add income or expenses

## 📱 Usage Guide

### Adding Transactions
1. Navigate to the right sidebar (visible on all pages)
2. Select the date, type (Income/Expense), and category
3. Enter amount and description
4. Optionally: Mark as recurring and select frequency
5. Optionally: Add a mood to track emotional spending
6. Click "Add Transaction"

### Managing Custom Categories
1. Click "Add Custom Category" button in the right sidebar
2. Enter your category name (e.g., "Coffee", "Gym", "Side Hustle")
3. The category will be immediately available for use

### Viewing Your Portfolio
1. Click "💼 Stock Portfolio" in the navigation menu
2. Add stocks with ticker, category, date, and investment amount
3. View your portfolio distribution and performance metrics

### Getting Live News
1. Click "📰 News" in the navigation menu
2. Select your preferred recency filter
3. Click on article titles to read more

**To enable live news:**
- Get a free API key from [NewsAPI.org](https://newsapi.org/)
- Open `src/main/java/com/financetracker/NewsController.java`
- Replace `YOUR_API_KEY_HERE` with your actual API key
- Rebuild the application

### Projecting Your Financial Future
1. Click "📈 Projections" in the navigation menu
2. Review your current holdings and average cashflow
3. Adjust parameters: monthly income, savings rate, investment return
4. Select a time horizon (6 months to 10 years)
5. Click "Generate Projection" to see your financial forecast

### Managing Bank Holdings
1. Click "🏦 Bank Holdings" in the navigation menu
2. Add accounts with type, principal, interest rate, and start date
3. Use the calculators to plan future investments
4. View your holdings in the bar chart

## 🎨 Color Scheme

- **Background**: Dark (#121212, #1a1a1a, #1e1e1e, #212121)
- **Primary Accent**: Neon Green (#00FF00)
- **Secondary Accent**: Light Blue (#55AAFF)
- **Warning/Negative**: Red (#FF5555)
- **Info**: Orange (#FFAA00)
- **Text**: White (#FFFFFF) and Gray (#AAAAAA)

## 🗄️ Database Schema

The application uses SQLite with the following main tables:
- `users`: User accounts and authentication
- `transactions`: All income and expense records
- `custom_categories`: User-defined transaction categories
- `stock_portfolio`: Stock investment records
- `bank_holdings`: Bank account and deposit records

## 🔧 Technical Details

### Technologies Used
- **JavaFX 21**: Modern UI framework
- **SQLite**: Lightweight embedded database
- **BCrypt**: Secure password hashing
- **OkHttp**: HTTP client for news API
- **Gson**: JSON parsing
- **Maven**: Build and dependency management

### Key Features Implementation
- **Recurring Transactions**: Automatic generation based on frequency
- **Real-time Updates**: Holdings display updates after each transaction
- **Placeholder Data**: Sample data shown when no user data exists
- **Responsive Charts**: All charts update dynamically with data changes
- **Secure Authentication**: Passwords are hashed using BCrypt

## 📊 Features Checklist

✅ Merged Dashboard and Transactions  
✅ Placeholder values in all views  
✅ Live news feed with recency filters  
✅ Fixed mood log color scheme  
✅ UI overhaul with larger text and dynamic menu  
✅ Welcome message with username  
✅ Enhanced holdings display with charts  
✅ Comprehensive categorization system  
✅ Recurring transaction support  
✅ Financial projections with forecasting  
✅ Visualizations across all views  

## 🔐 Security Notes

- Passwords are hashed using BCrypt before storage
- No passwords are stored in plain text
- Database file (`financetracker.db`) contains all user data
- Keep your database file secure and backed up

## 🐛 Known Limitations

1. **Stock Prices**: Current implementation uses simulated values. Real-time prices require API integration.
2. **News API**: Requires API key from NewsAPI.org for live news (placeholder news shown by default)
3. **Export/Import**: Data export and import features are planned for future release
4. **Multi-currency**: Currently supports USD only

## 🚀 Future Enhancements

- Real-time stock price integration
- Multiple currency support
- Budget planning and alerts
- Bill reminders
- Receipt scanning
- Cloud synchronization
- Mobile companion app
- Advanced reporting and analytics
- Tax preparation assistance

## 📝 License

[Your License Here]

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For issues, questions, or suggestions, please open an issue on the repository.

---

**Made with ❤️ using JavaFX**
