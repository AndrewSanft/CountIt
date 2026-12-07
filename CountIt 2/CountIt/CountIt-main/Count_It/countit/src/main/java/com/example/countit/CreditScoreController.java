package com.example.countit;

import java.io.IOException;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

public class CreditScoreController {

    private static final double MIN_SCORE = 300;
    private static final double MAX_SCORE = 850;
    private static final double FAIR_START = 580;
    private static final double GOOD_START = 670;

    private static final double W_PAYMENT = 0.35;
    private static final double W_OWED = 0.30;
    private static final double W_LENGTH = 0.15;
    private static final double W_NEW = 0.10;
    private static final double W_MIX = 0.10;

    private static final String RED = "#d9534f";
    private static final String YELLOW = "#f0ad4e";
    private static final String GREEN = "#4caf50";

    @FXML private TextField onTimeField;
    @FXML private TextField balanceField;
    @FXML private TextField limitField;
    @FXML private TextField historyField;
    @FXML private TextField inquiriesField;
    @FXML private CheckBox cardCheck;
    @FXML private CheckBox autoCheck;
    @FXML private CheckBox mortgageCheck;
    @FXML private CheckBox studentCheck;
    @FXML private CheckBox personalCheck;

    @FXML private Pane meterPane;
    @FXML private Label scoreLabel;
    @FXML private Label ratingLabel;
    @FXML private Label errorLabel;
    @FXML private Label paymentResult;
    @FXML private Label owedResult;
    @FXML private Label lengthResult;
    @FXML private Label newResult;
    @FXML private Label mixResult;

    @FXML
    public void initialize() {
        drawMeter(null);
        User user = User.getCurrentUser();
        if (user != null) {
            int userId = Expenditure.getUserIdByUsername(user.getUsername());
            if (userId != -1) {
                // Populate fields from expenditures table if saved previously
                double onTime = getCreditExpense(userId, "Credit: On-Time Pct");
                if (onTime > 0) {
                    onTimeField.setText(format(onTime));
                    balanceField.setText(format(getCreditExpense(userId, "Credit: Balances")));
                    limitField.setText(format(getCreditExpense(userId, "Credit: Limits")));
                    historyField.setText(format(getCreditExpense(userId, "Credit: History Years")));
                    inquiriesField.setText(format(getCreditExpense(userId, "Credit: Inquiries")));
                    cardCheck.setSelected(getCreditExpense(userId, "Credit: Has Card") == 1.0);
                    autoCheck.setSelected(getCreditExpense(userId, "Credit: Has Auto") == 1.0);
                    mortgageCheck.setSelected(getCreditExpense(userId, "Credit: Has Mortgage") == 1.0);
                    studentCheck.setSelected(getCreditExpense(userId, "Credit: Has Student") == 1.0);
                    personalCheck.setSelected(getCreditExpense(userId, "Credit: Has Personal") == 1.0);
                    calculateScore();
                }
            }
        }
    }

    @FXML
    private void calculateScore() {
        try {
            double onTimePct = readNumber(onTimeField, "On-time payments", 0, 100);
            double balances = readNumber(balanceField, "Total balances", 0, 10000000);
            double limits = readNumber(limitField, "Total credit limits", 0, 10000000);
            double years = readNumber(historyField, "Credit history length", 0, 100);
            double inquiries = readNumber(inquiriesField, "New accounts/inquiries", 0, 100);

            int types = 0;
            if (cardCheck.isSelected()) types++;
            if (autoCheck.isSelected()) types++;
            if (mortgageCheck.isSelected()) types++;
            if (studentCheck.isSelected()) types++;
            if (personalCheck.isSelected()) types++;

            double payment = paymentScore(onTimePct);
            double owed = owedScore(balances, limits);
            double length = lengthScore(years);
            double newCredit = newCreditScore(inquiries);
            double mix = mixScore(types);

            double weighted = W_PAYMENT * payment +
                              W_OWED * owed +
                              W_LENGTH * length +
                              W_NEW * newCredit +
                              W_MIX * mix;

            int score = (int) Math.round(MIN_SCORE + weighted * (MAX_SCORE - MIN_SCORE));

            scoreLabel.setText(String.valueOf(score));
            showRating(score);
            drawMeter(score);

            paymentResult.setText(percent(payment));
            owedResult.setText(percent(owed));
            lengthResult.setText(percent(length));
            newResult.setText(percent(newCredit));
            mixResult.setText(percent(mix));

            errorLabel.setVisible(false);

            // Store credit answers directly into the expenditures database table
            User user = User.getCurrentUser();
            if (user != null) {
                int userId = Expenditure.getUserIdByUsername(user.getUsername());
                String currentDate = LocalDate.now().toString();

                Expenditure.saveHistoricalExpense(userId, "Credit: On-Time Pct", onTimePct, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Balances", balances, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Limits", limits, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: History Years", years, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Inquiries", inquiries, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Has Card", cardCheck.isSelected() ? 1.0 : 0.0, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Has Auto", autoCheck.isSelected() ? 1.0 : 0.0, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Has Mortgage", mortgageCheck.isSelected() ? 1.0 : 0.0, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Has Student", studentCheck.isSelected() ? 1.0 : 0.0, currentDate);
                Expenditure.saveHistoricalExpense(userId, "Credit: Has Personal", personalCheck.isSelected() ? 1.0 : 0.0, currentDate);
            }

        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
        }
    }

    // Helper to fetch saved credit data values from expenditures table
    private double getCreditExpense(int userId, String categoryName) {
        String sql = "SELECT amount FROM expenditures WHERE user_id = ? AND category = ? LIMIT 1";
        try (java.sql.Connection conn = Database.production().getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, categoryName);
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("amount");
                }
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private double paymentScore(double onTimePct) {
        return Math.pow(onTimePct / 100.0, 3);
    }

    private double owedScore(double balances, double limits) {
        double utilization;
        if (limits <= 0) {
            utilization = balances > 0 ? 1.0 : 0.0;
        } else {
            utilization = Math.min(balances / limits, 1.0);
        }
        if (utilization <= 0.10) {
            return 1.0;
        }
        return 1.0 - (utilization - 0.10) / 0.90;
    }

    private double lengthScore(double years) {
        return Math.min(years / 20.0, 1.0);
    }

    private double newCreditScore(double inquiries) {
        return Math.max(0.0, 1.0 - inquiries * 0.2);
    }

    private double mixScore(int types) {
        return Math.min(types / 4.0, 1.0);
    }

    private void drawMeter(Integer score) {
        meterPane.getChildren().clear();

        double cx = 230;
        double cy = 220;
        double r = 180;

        double fairFrac = (FAIR_START - MIN_SCORE) / (MAX_SCORE - MIN_SCORE);
        double goodFrac = (GOOD_START - MIN_SCORE) / (MAX_SCORE - MIN_SCORE);

        addZone(cx, cy, r, 0.0, fairFrac, RED);
        addZone(cx, cy, r, fairFrac, goodFrac, YELLOW);
        addZone(cx, cy, r, goodFrac, 1.0, GREEN);

        Text low = new Text(cx - r - 17, cy + 28, "300");
        Text high = new Text(cx + r - 17, cy + 28, "850");
        meterPane.getChildren().addAll(low, high);

        if (score != null) {
            double frac = (score - MIN_SCORE) / (MAX_SCORE - MIN_SCORE);
            frac = Math.max(0.0, Math.min(1.0, frac));
            double angle = Math.toRadians(180 - frac * 180);
            double length = r - 30;

            Line needle = new Line(cx, cy,
                    cx + length * Math.cos(angle),
                    cy - length * Math.sin(angle));
            needle.setStroke(Color.web("#333333"));
            needle.setStrokeWidth(5);

            Circle hub = new Circle(cx, cy, 10, Color.web("#333333"));
            meterPane.getChildren().addAll(needle, hub);
        }
    }

    private void addZone(double cx, double cy, double r,
                         double a, double b, String color) {
        Arc arc = new Arc(cx, cy, r, r, 180 - b * 180, (b - a) * 180);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.web(color));
        arc.setStrokeWidth(34);
        meterPane.getChildren().add(arc);
    }

    private void showRating(int score) {
        String text;
        String color;
        if (score < FAIR_START) {
            text = "Poor";
            color = RED;
        } else if (score < GOOD_START) {
            text = "Fair";
            color = "#d58512";
        } else {
            text = "Good";
            color = GREEN;
        }
        ratingLabel.setText(text);
        ratingLabel.setStyle("-fx-text-fill: " + color + 
                "; -fx-font-size: 28px; -fx-font-weight: bold;");
    }

    private double readNumber(TextField field, String name, double min, double max) {
        String text = field.getText() == null ? "" : field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " is required.");
        }
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a number.");
        }
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(
                    String.format("%s must be between %.0f and %.0f.", name, min, max));
        }
        return value;
    }

    private String percent(double subScore) {
        String.format("%.0f / 100", subScore * 100);
        return String.format("%.0f / 100", subScore * 100);
    }

    private String format(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}