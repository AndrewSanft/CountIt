package com.example.countit;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** All Together page: compares the user's total budget with the expenses saved on the Expenditure page. */
public class AllTogetherController {

    private static final String BUDGET_KEY = "Total Budget";   // saved in the budgets table via User.saveBudget

    @FXML private TextField totalBudgetField;
    @FXML private ComboBox<String> yearComboBox;
    @FXML private ComboBox<String> monthComboBox;
    @FXML private Label errorLabel;
    @FXML private Label summaryLabel;
    @FXML private Label percentLabel;
    @FXML private ProgressBar usageBar;
    @FXML private TextArea breakdownArea;

    private static final String RED = "-fx-text-fill: #d9534f; -fx-font-size: 20px; -fx-font-weight: bold;";
    private static final String GREEN = "-fx-text-fill: #2f9e0e; -fx-font-size: 20px; -fx-font-weight: bold;";

    @FXML
    public void initialize() {
        int currentYear = LocalDate.now().getYear();
        yearComboBox.getItems().addAll(
                String.valueOf(currentYear - 2), String.valueOf(currentYear - 1),
                String.valueOf(currentYear), String.valueOf(currentYear + 1));
        yearComboBox.setValue(String.valueOf(currentYear));

        monthComboBox.getItems().addAll("01", "02", "03", "04", "05", "06",
                "07", "08", "09", "10", "11", "12", BudgetComparison.WHOLE_YEAR);
        monthComboBox.setValue(String.format("%02d", LocalDate.now().getMonthValue()));

        User user = User.getCurrentUser();
        if (user == null) return;

        // Restore the saved budget and show the comparison right away
        double saved = user.getBudget(BUDGET_KEY);
        if (saved > 0) {
            totalBudgetField.setText(String.valueOf(saved));
            runComparison(user, saved);
        }

        // Re-run when the period changes (only once a budget exists)
        yearComboBox.setOnAction(e -> compareAll());
        monthComboBox.setOnAction(e -> compareAll());
    }

    /** COMPARE button: total budget vs. the expenses for the chosen month or year. */
    @FXML
    private void compareAll() {
        User user = User.getCurrentUser();
        if (user == null) {
            showError("Please log in first.");
            return;
        }
        String text = totalBudgetField.getText() == null ? ""
                : totalBudgetField.getText().trim().replace("$", "").replace(",", "");
        if (text.isEmpty()) {
            showError("Enter your total budget first.");
            return;
        }
        double budget;
        try {
            budget = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            showError("Total budget must be a number.");
            return;
        }
        if (!Double.isFinite(budget) || budget <= 0) {
            showError("Total budget must be greater than 0.");
            return;
        }

        user.saveBudget(BUDGET_KEY, budget);   // remembered for next time
        runComparison(user, budget);
    }

    private void runComparison(User user, double budget) {
        try {
            BudgetComparison.Result r = BudgetComparison.compare(
                    user.getUserId(), yearComboBox.getValue(), monthComboBox.getValue(), budget);
            show(r);
        } catch (SQLException e) {
            showError("Could not read expenses: " + e.getMessage());
        }
    }

    private void show(BudgetComparison.Result r) {
        if (r.overBudget) {
            summaryLabel.setStyle(RED);
            summaryLabel.setText(String.format("Over budget by $%,.2f  (spent $%,.2f of $%,.2f)",
                    -r.remaining, r.totalSpent, r.totalBudget));
        } else {
            summaryLabel.setStyle(GREEN);
            summaryLabel.setText(String.format("$%,.2f left  (spent $%,.2f of $%,.2f)",
                    r.remaining, r.totalSpent, r.totalBudget));
        }

        percentLabel.setText(String.format("%.1f%% of budget used  -  %s", r.percentUsed, r.period));
        usageBar.setProgress(Math.min(r.percentUsed / 100.0, 1.0));

        StringBuilder sb = new StringBuilder();
        if (r.breakdown.isEmpty()) {
            sb.append("No expenses saved for ").append(r.period).append(".\n")
              .append("Add some on the Expenditure page.\n");
        }
        for (Map.Entry<String, Double> e : r.breakdown.entrySet()) {
            sb.append(String.format("%-30s $%,.2f%n", e.getKey(), e.getValue()));
        }
        sb.append(String.format("%n%-30s $%,.2f%n", "TOTAL SPENT", r.totalSpent));
        breakdownArea.setText(sb.toString());

        errorLabel.setVisible(false);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}
