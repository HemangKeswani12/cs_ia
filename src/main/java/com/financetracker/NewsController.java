package com.financetracker;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class NewsController {

    @FXML
    private VBox newsContainer;
    @FXML
    private Label errorMessageLabel;
    @FXML
    private ComboBox<String> recencyFilterComboBox;
    @FXML
    private ProgressIndicator loadingIndicator;

    private static final String NEWS_API_KEY = "feae728a21084f55a0a33d29871a8df9"; // Users should replace this
    private static final String NEWS_API_URL = "https://newsapi.org/v2/everything?q=finance+OR+stock+OR+market&language=en&sortBy=publishedAt&apiKey=";

    @FXML
    public void initialize() {
        errorMessageLabel.setText("");
        loadingIndicator.setVisible(false);
        
        recencyFilterComboBox.getItems().addAll("Last Hour", "Last 6 Hours", "Last 24 Hours", "Last Week", "Last Month");
        recencyFilterComboBox.setValue("Last 24 Hours");
        recencyFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> loadNews());

        loadNews();
    }

    @FXML
    private void handleRefreshNews() {
        loadNews();
    }

    private void loadNews() {
        newsContainer.getChildren().clear();
        errorMessageLabel.setText("");
        loadingIndicator.setVisible(true);

        // Load news in background thread
        new Thread(() -> {
            try {
                String fromDate = getFromDateForFilter(recencyFilterComboBox.getValue());
                String apiUrl = NEWS_API_URL + NEWS_API_KEY + "&from=" + fromDate;

                // Check if API key is set
                if (NEWS_API_KEY.equals("YOUR_API_KEY_HERE")) {
                    Platform.runLater(() -> {
                        loadingIndicator.setVisible(false);
                        loadPlaceholderNews();
                    });
                    return;
                }

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(10, TimeUnit.SECONDS)
                        .readTimeout(10, TimeUnit.SECONDS)
                        .build();

                Request request = new Request.Builder()
                        .url(apiUrl)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String jsonData = response.body().string();
                        JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                        JsonArray articles = jsonObject.getAsJsonArray("articles");

                        Platform.runLater(() -> {
                            loadingIndicator.setVisible(false);
                            if (articles.size() == 0) {
                                errorMessageLabel.setText("No news articles found for the selected filter.");
                            } else {
                                for (int i = 0; i < Math.min(articles.size(), 20); i++) {
                                    JsonObject article = articles.get(i).getAsJsonObject();
                                    String title = article.get("title").getAsString();
                                    String description = article.has("description") && !article.get("description").isJsonNull() 
                                                        ? article.get("description").getAsString() 
                                                        : "No description available.";
                                    String url = article.get("url").getAsString();
                                    String publishedAt = article.get("publishedAt").getAsString();
                                    String source = article.getAsJsonObject("source").get("name").getAsString();

                                    addNewsArticle(title, description, url, publishedAt, source);
                                }
                            }
                        });
                    } else {
                        Platform.runLater(() -> {
                            loadingIndicator.setVisible(false);
                            errorMessageLabel.setText("Failed to fetch news. Status: " + response.code());
                        });
                    }
                }
            } catch (IOException e) {
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    errorMessageLabel.setText("Network error: " + e.getMessage() + ". Showing sample news.");
                    loadPlaceholderNews();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    errorMessageLabel.setText("Error loading news: " + e.getMessage() + ". Showing sample news.");
                    loadPlaceholderNews();
                });
            }
        }).start();
    }

    private void loadPlaceholderNews() {
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        
        addNewsArticle(
            "Stock Market Reaches New Heights Amid Economic Recovery",
            "Major indices closed at record highs today as investors showed renewed confidence in the economic outlook. Tech stocks led the rally with strong performances across the board.",
            "https://www.reuters.com/markets/",
            currentTime,
            "Reuters"
        );

        addNewsArticle(
            "Federal Reserve Maintains Interest Rates, Signals Cautious Approach",
            "The Federal Reserve announced it will keep interest rates steady while monitoring inflation trends. Economists expect gradual policy adjustments in the coming months.",
            "https://www.bloomberg.com/economics",
            currentTime,
            "Bloomberg"
        );

        addNewsArticle(
            "Tech Giants Report Strong Q4 Earnings",
            "Leading technology companies exceeded analyst expectations with robust quarterly earnings. Cloud computing and AI investments continue to drive growth.",
            "https://www.cnbc.com/technology/",
            currentTime,
            "CNBC"
        );

        addNewsArticle(
            "Global Markets React to Trade Policy Changes",
            "International markets showed mixed reactions to new trade agreements announced this week. Analysts predict ongoing volatility as policies take effect.",
            "https://www.ft.com/global-economy",
            currentTime,
            "Financial Times"
        );

        addNewsArticle(
            "Cryptocurrency Market Shows Signs of Stabilization",
            "After months of volatility, major cryptocurrencies are finding stable price levels. Institutional adoption continues to grow despite regulatory uncertainty.",
            "https://www.coindesk.com/",
            currentTime,
            "CoinDesk"
        );

        addNewsArticle(
            "Sustainable Investing Gains Momentum Among Millennials",
            "ESG-focused investment funds see record inflows as younger investors prioritize environmental and social responsibility in their portfolios.",
            "https://www.wsj.com/finance",
            currentTime,
            "Wall Street Journal"
        );

        Label noteLabel = new Label("Note: These are sample articles. To see live news, get a free API key from newsapi.org and update the NEWS_API_KEY in NewsController.java");
        noteLabel.setStyle("-fx-text-fill: #FFAA00; -fx-font-size: 13px; -fx-padding: 15; -fx-background-color: #2a2200; -fx-background-radius: 5;");
        noteLabel.setWrapText(true);
        newsContainer.getChildren().add(0, noteLabel);
    }

    private void addNewsArticle(String title, String content, String url, String publishedAt, String source) {
        VBox articleBox = new VBox(8);
        articleBox.setStyle("-fx-background-color: #212121; -fx-padding: 15; -fx-background-radius: 8; -fx-border-color: #333333; -fx-border-width: 1; -fx-border-radius: 8;");

        // Title as hyperlink
        Hyperlink titleLink = new Hyperlink(title);
        titleLink.setStyle("-fx-text-fill: #00FF00; -fx-font-size: 17px; -fx-font-weight: bold; -fx-underline: true;");
        titleLink.setWrapText(true);
        titleLink.setOnAction(event -> {
            try {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
            } catch (Exception e) {
                System.out.println("Error opening link: " + e.getMessage());
            }
        });

        // Source and date
        Label metaLabel = new Label(source + " • " + formatPublishedDate(publishedAt));
        metaLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 13px;");

        // Content
        TextFlow contentTextFlow = new TextFlow();
        Text contentText = new Text(content);
        contentText.setStyle("-fx-fill: #CCCCCC; -fx-font-size: 14px;");
        contentTextFlow.getChildren().add(contentText);

        articleBox.getChildren().addAll(titleLink, metaLabel, contentTextFlow);
        newsContainer.getChildren().add(articleBox);
    }

    private String formatPublishedDate(String publishedAt) {
        try {
            // Parse ISO format date
            LocalDateTime dateTime = LocalDateTime.parse(publishedAt.substring(0, 19));
            LocalDateTime now = LocalDateTime.now();
            
            long minutes = java.time.Duration.between(dateTime, now).toMinutes();
            
            if (minutes < 60) {
                return minutes + " minutes ago";
            } else if (minutes < 1440) {
                return (minutes / 60) + " hours ago";
            } else {
                return (minutes / 1440) + " days ago";
            }
        } catch (Exception e) {
            return publishedAt;
        }
    }

    private String getFromDateForFilter(String filter) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from;

        switch (filter) {
            case "Last Hour":
                from = now.minusHours(1);
                break;
            case "Last 6 Hours":
                from = now.minusHours(6);
                break;
            case "Last 24 Hours":
                from = now.minusDays(1);
                break;
            case "Last Week":
                from = now.minusWeeks(1);
                break;
            case "Last Month":
                from = now.minusMonths(1);
                break;
            default:
                from = now.minusDays(1);
        }

        return from.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}