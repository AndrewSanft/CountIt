package com.example.countit;

import java.io.IOException;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SubscriptionsController {
    @FXML private TextField nameField;
    @FXML private TextField paymentField;
    @FXML private TextField removalField;

    @FXML private StackedBarChart<String, Number> subscriptionsBarGraph;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        subscriptionsBarGraph.setAnimated(false);
        User user = User.getCurrentUser();
        if (user == null) {
            return;
        }
        loadChart(user);
    }

    @FXML
    public void loadChart(User user) {
        showError("");

        subscriptionsBarGraph.getData().clear();
        List<User.Subscription> subscriptionList = user.getSubscriptions();
        if (!subscriptionList.isEmpty()) {
            XYChart.Series<String, Number> amountBar = new XYChart.Series<>();
            amountBar.setName("Monthly Payment");

            for (User.Subscription item : subscriptionList) {
                String subscriptionName = item.getSubscriptionName();
                double subscriptionAmount = item.getSubscriptionAmount();

                amountBar.getData().add(new XYChart.Data<>(subscriptionName, subscriptionAmount));
            }

            // Add amountBar to the chart
            subscriptionsBarGraph.getData().addAll(amountBar);
        }
    }

    @FXML
    public void addSubscriptionPressed() {
        String newSubscriptionAmountSTR = paymentField.getText().trim();
        String newSubscriptionNameSTR = nameField.getText().trim();
        double newSubscriptionAmount = 0;
        String newSubscriptionName = "Default";
        
        if (!newSubscriptionAmountSTR.isEmpty() && !newSubscriptionNameSTR.isEmpty()) {
            try {
                newSubscriptionAmount = Math.abs(Double.parseDouble(newSubscriptionAmountSTR));
                newSubscriptionName = newSubscriptionNameSTR;
                User user = User.getCurrentUser();
                if (user != null) {
                    user.addSubscription(newSubscriptionName, newSubscriptionAmount);
                    loadChart(user);
                    
                    paymentField.clear();
                    nameField.clear();
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format for subscription inputs.");
                showError("Please enter a valid number for the monthly payment.");
            }
        } else {
            showError("Please fill in all subscription details.");
        }
    }

    @FXML
    public void removeSubscriptionPressed() {
        String subscriptionNameToRemove = removalField.getText().trim();
        if (!subscriptionNameToRemove.isEmpty()) {
            User user = User.getCurrentUser();
            if (user != null) {
                user.removeSubscription(subscriptionNameToRemove);
                loadChart(user);
                removalField.clear();
            }
        } else {
            showError("Please enter the name of the subscription to remove.");
        }
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
        }
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}
