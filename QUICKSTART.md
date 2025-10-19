# FinanceTracker - Quick Start Guide

## 🚀 Running the Application

### Option 1: Using Maven
```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.financetracker.Launcher"
```

### Option 2: Using the JAR (after building)
```bash
mvn package
java -jar target/FinanceTracker-1.0.0.jar
```

## 📝 First Steps

### 1. Create Your Account
- Launch the application
- Click "Register" on the login screen
- Choose a username and password
- Click "Register" to create your account

### 2. Log In
- Enter your username and password
- Click "Login"
- You'll see a personalized welcome message!

### 3. Add Your First Transaction
Look at the **right sidebar** - it's always available!

**Example - Adding Salary:**
- Date: Select today
- Type: Income
- Category: Salary
- Amount: 5000
- Description: Monthly salary
- Click "Add Transaction"

**Example - Adding Expense:**
- Date: Select today
- Type: Expense
- Category: Food
- Amount: 50
- Description: Groceries
- Mood: Happy (optional)
- Click "Add Transaction"

### 4. Explore the Dashboard
The **main view** shows:
- Summary cards with totals
- Pie chart of spending by category
- Line chart of balance over time
- All your transactions in a table

**Try the filters:**
- Search for specific transactions
- Filter by Type (Income/Expense)
- Filter by Category
- Sort by date or amount

## 💡 Key Features to Try

### Add a Recurring Expense
Perfect for monthly bills!
1. In the right sidebar, fill in transaction details
2. Check "Recurring"
3. Select frequency (Monthly for bills)
4. Click "Add Transaction"
5. The system will automatically create future instances!

### Create a Custom Category
1. Click "Add Custom Category" (right sidebar)
2. Enter name like "Coffee" or "Gym"
3. It's now available in the category dropdown!

### Track Stock Investments
1. Click "💼 Stock Portfolio" in the left menu
2. Add stocks with:
   - Ticker (e.g., AAPL)
   - Category (Personal/Work/Investment)
   - Date purchased
   - Investment amount
3. View your portfolio distribution in the pie chart!

### See Your Financial Future
1. Click "📈 Projections"
2. Review your current stats
3. Adjust:
   - Monthly income
   - Savings rate (% of income saved)
   - Expected investment return
4. Select time horizon (1 year, 5 years, etc.)
5. Click "Generate Projection"
6. See conservative, moderate, and aggressive scenarios!

### Track Your Spending Mood
1. When adding transactions, select a mood
2. Click "😊 Mood Log" to see:
   - Pie chart of your mood distribution
   - Statistics about your emotional spending
   - All mood-tracked transactions

### Manage Bank Accounts
1. Click "🏦 Bank Holdings"
2. Add accounts (Savings, Fixed Deposits, etc.)
3. View interest calculations
4. Use the built-in calculators for planning

### Get Financial News
1. Click "📰 News"
2. Select recency filter (Last 24 Hours, Last Week, etc.)
3. Click article titles to read more
4. **Note**: To get live news, you need a free API key from NewsAPI.org

## 🎯 Pro Tips

### Tip 1: Use Categories Wisely
Predefined categories: Personal, Work, Household, Entertainment, Food, Transport, Utilities, Healthcare, Education, Investment, Salary, Freelance, Shopping, Travel

Create custom ones for specific tracking (e.g., "Vacation Fund", "Car Maintenance")

### Tip 2: Check the Bottom Bar
The **bottom bar** always shows:
- Total holdings value
- Mini pie chart of asset allocation
- 7-day balance trend

### Tip 3: Track Everything
- Add both income AND expenses
- Use moods to understand emotional spending
- Set up recurring transactions for bills
- Categorize stock investments

### Tip 4: Use Projections for Goals
Want to save for a house? Use projections to see:
- How much you'll have in X years
- If your savings rate is sufficient
- Different scenarios (conservative vs aggressive)

## 📊 Understanding Your Data

### Dashboard Summary Cards
- **Total Income**: All income transactions
- **Total Expenses**: All expense transactions  
- **Net Balance**: Income minus Expenses

### Holdings Breakdown
Your total holdings include:
- Cash: Income - Expenses
- Stocks: Investment portfolio value
- Bank: Bank accounts with interest

### Charts Meaning
- **Spending Pie Chart**: Where your money goes
- **Balance Line Chart**: Your financial growth over time
- **Mini Holdings Pie**: Asset allocation snapshot
- **7-Day Trend**: Recent balance changes

## ⚠️ Important Notes

### Data Storage
- All data is stored in `financetracker.db`
- **Backup this file regularly!**
- It's in the same folder as the application

### Security
- Passwords are securely hashed
- Keep your database file safe
- Don't share your password

### Recurring Transactions
- Processed automatically on app launch
- Creates transactions from last occurrence to today
- Checks for duplicates to avoid double-entries

## 🆘 Troubleshooting

### "Invalid input" errors?
- Make sure amounts are numbers (e.g., 50.00)
- Dates should be selected from calendar
- All required fields must be filled

### Not seeing any data?
- Add some transactions first!
- Placeholder/sample data is shown when you have no real data

### News not loading?
- Check your internet connection
- If using API: verify API key is correct
- Sample news is shown without API key

### Charts not updating?
- Add more transactions
- Some charts need multiple data points
- Try refreshing the view (navigate away and back)

## 🎓 Learning Path

**Day 1:** Add income and expenses, explore dashboard  
**Day 2:** Create custom categories, set up recurring bills  
**Day 3:** Add stock portfolio, view holdings  
**Day 4:** Track moods with transactions  
**Day 5:** Use projections to plan your financial future  

## 📞 Need Help?

- Check the full README.md for detailed documentation
- All features have placeholder data to show you what to expect
- Hover over buttons to see tooltips (coming in future updates)

---

**Ready to take control of your finances? Start adding transactions now!** 🚀
