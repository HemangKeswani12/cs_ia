package com.financetracker;

import java.time.LocalDate;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Stock {

    private final IntegerProperty id;
    private final IntegerProperty userId;
    private final StringProperty ticker;
    private final StringProperty category;
    private final ObjectProperty<LocalDate> investmentDate;
    private final DoubleProperty investmentPrice;
    private final DoubleProperty currentValue;
    private final DoubleProperty roi;
    private final DoubleProperty profit;

    public Stock(int id, int userId, String ticker, LocalDate investmentDate, double investmentPrice, double currentValue, String category) {
        this.id = new SimpleIntegerProperty(id);
        this.userId = new SimpleIntegerProperty(userId);
        this.ticker = new SimpleStringProperty(ticker);
        this.category = new SimpleStringProperty(category);
        this.investmentDate = new SimpleObjectProperty<>(investmentDate);
        this.investmentPrice = new SimpleDoubleProperty(investmentPrice);
        this.currentValue = new SimpleDoubleProperty(currentValue);
        this.roi = new SimpleDoubleProperty((currentValue - investmentPrice) / investmentPrice * 100);
        this.profit = new SimpleDoubleProperty(currentValue - investmentPrice);
    }

    // Backward compatibility constructor
    public Stock(int id, int userId, String ticker, LocalDate investmentDate, double investmentPrice, double currentValue) {
        this(id, userId, ticker, investmentDate, investmentPrice, currentValue, "Personal");
    }

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public int getUserId() {
        return userId.get();
    }

    public IntegerProperty userIdProperty() {
        return userId;
    }

    public String getTicker() {
        return ticker.get();
    }

    public StringProperty tickerProperty() {
        return ticker;
    }

    public String getCategory() {
        return category.get();
    }

    public StringProperty categoryProperty() {
        return category;
    }

    public LocalDate getInvestmentDate() {
        return investmentDate.get();
    }

    public ObjectProperty<LocalDate> investmentDateProperty() {
        return investmentDate;
    }

    public double getInvestmentPrice() {
        return investmentPrice.get();
    }

    public DoubleProperty investmentPriceProperty() {
        return investmentPrice;
    }

    public double getCurrentValue() {
        return currentValue.get();
    }

    public DoubleProperty currentValueProperty() {
        return currentValue;
    }

    public double getRoi() {
        return roi.get();
    }

    public DoubleProperty roiProperty() {
        return roi;
    }

    public double getProfit() {
        return profit.get();
    }

    public DoubleProperty profitProperty() {
        return profit;
    }
}
