
package com.example.countit;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class BudgetController {

    @FXML private TextField housingField;
    @FXML private TextField foodField;
    @FXML private TextField transportField;
    @FXML private TextField entertainmentField;
    @FXML private TextField savingsField;

    @FXML private PieChart budgetPieChart;
    @FXML private Label errorLabel;

    // Load saved budget when the page opens
    @FXML
    public void initialize() {

        User user = User.getCurrentUser();

        if (user == null) {
            return;
        }

        housingField.setText(String.valueOf(user.getBudget("Housing")));
        foodField.setText(String.valueOf(user.getBudget("Food")));
        transportField.setText(String.valueOf(user.getBudget("Transportation")));
        entertainmentField.setText(String.valueOf(user.getBudget("Entertainment")));
        savingsField.setText(String.valueOf(user.getBudget("Savings")));

        // Restore the pie chart
        displayChart(user);
    }

    // Save the budget when UPDATE is clicked
    @FXML
    private void updateBudget() {

        try {
            double housing = getAmount(housingField);
            double food = getAmount(foodField);
            double transport = getAmount(transportField);
            double entertainment = getAmount(entertainmentField);
            double savings = getAmount(savingsField);

            double total = housing + food + transport
                         + entertainment + savings;

            if (!Double.isFinite(total) || total <= 0) {
                showError("Enter a positive budget amount.");
                return;
            }

            User user = User.getCurrentUser();

            if (user == null) {
                showError("Please log in first.");
                return;
            }

            // Save budget to the current user
            user.saveBudget("Housing", housing);
            user.saveBudget("Food", food);
            user.saveBudget("Transportation", transport);
            user.saveBudget("Entertainment", entertainment);
            user.saveBudget("Savings", savings);

            // Update pie chart
            displayChart(user);

            if (errorLabel != null) {
                errorLabel.setVisible(false);
            }

        } catch (NumberFormatException e) {
            showError("Please enter valid, non-negative numbers.");
        }
    }

    // Display the user's saved budget in the pie chart
    private void displayChart(User user) {

        budgetPieChart.getData().clear();

        double housing = user.getBudget("Housing");
        double food = user.getBudget("Food");
        double transport = user.getBudget("Transportation");
        double entertainment = user.getBudget("Entertainment");
        double savings = user.getBudget("Savings");

        double total = housing + food + transport
                     + entertainment + savings;

        if (total > 0) {
            budgetPieChart.getData().addAll(
                new PieChart.Data("Housing", housing),
                new PieChart.Data("Food", food),
                new PieChart.Data("Transportation", transport),
                new PieChart.Data("Entertainment", entertainment),
                new PieChart.Data("Savings", savings)
            );
        }
    }

    // Convert a TextField value to a number
    private double getAmount(TextField field) {

        String text = field.getText().trim();

        if (text.isEmpty()) {
            return 0;
        }

        double amount = Double.parseDouble(text);

        if (!Double.isFinite(amount) || amount < 0) {
            throw new NumberFormatException();
        }

        return amount;
    }

    // Show an error message
    private void showError(String message) {

        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
        }
    }

    // Return to dashboard
    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}

