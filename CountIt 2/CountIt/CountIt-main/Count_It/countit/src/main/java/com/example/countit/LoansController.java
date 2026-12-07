package com.example.countit;

import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class LoansController {
    @FXML private TextField amountField;
    @FXML private TextField rateField;
    @FXML private TextField nameField;
    @FXML private TextField removalField;

    @FXML private StackedBarChart<String, Number> loansBarGraph;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        loansBarGraph.setAnimated(false);
        User user = User.getCurrentUser();
        if (user == null) {
            return;
        }
        loadChart(user);
    }

    @FXML
    public void loadChart(User user) {
        showError("");

        loansBarGraph.getData().clear();
        List<User.Loan> loanList = user.getLoans();
        if (!loanList.isEmpty()) {
            XYChart.Series<String, Number> amountBar = new XYChart.Series<>();
            amountBar.setName("Remaining Balance");
            XYChart.Series<String, Number> paymentDueBar = new XYChart.Series<>();
            paymentDueBar.setName("Next Payment Due");

            for (User.Loan item : loanList) {
                String loanName = item.getLoanName();
                double totalLoanAmount = item.getLoanAmount();
                double rate = item.getLoanRate();

                // Calculate next payment due (if rate is entered as percentage like 5 for 5%, divide by 100, or use directly if decimal)
                // Assuming rate is stored as a decimal (e.g., 0.2 for 20% or similar)
                double nextPaymentDue = totalLoanAmount * rate;
                
                // Fallback check: if rate was entered as a whole percentage (e.g., 20 instead of 0.2), handle it
                if (rate > 1.0 && rate <= 100.0) {
                    nextPaymentDue = totalLoanAmount * (rate / 100.0);
                }

                if (nextPaymentDue > totalLoanAmount) {
                    nextPaymentDue = totalLoanAmount;
                }

                double remainingBalance = totalLoanAmount - nextPaymentDue;

                amountBar.getData().add(new XYChart.Data<>(loanName, remainingBalance));
                paymentDueBar.getData().add(new XYChart.Data<>(loanName, nextPaymentDue));
            }
            
            // Add paymentDueBar first (bottom stack), then amountBar on top
            loansBarGraph.getData().addAll(paymentDueBar, amountBar);
        }
    }

    @FXML
    public void addLoanPressed() {
        String newLoanAmountSTR = amountField.getText().trim();
        String newLoanRateSTR = rateField.getText().trim();
        String newLoanNameSTR = nameField.getText().trim();
        double newLoanAmount = 0;
        float newLoanRate = 0;
        String newLoanName = "Default";
        
        if (!newLoanAmountSTR.isEmpty() && !newLoanRateSTR.isEmpty() && !newLoanNameSTR.isEmpty()) {
            try {
                newLoanAmount = Math.abs(Double.parseDouble(newLoanAmountSTR));
                newLoanRate = Math.abs(Float.parseFloat(newLoanRateSTR));
                newLoanName = newLoanNameSTR;
                User user = User.getCurrentUser();
                if (user != null) {
                    user.addLoan(newLoanAmount, newLoanRate, newLoanName);
                    loadChart(user);
                    
                    amountField.clear();
                    rateField.clear();
                    nameField.clear();
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format for loan inputs.");
                showError("Please enter valid, non-negative numbers for amount and rate.");
            }
        } else {
            showError("Please fill in all loan details.");
        }
    }

    @FXML
    public void removeLoanPressed() {
        String loanNameToRemove = removalField.getText().trim();
        if (!loanNameToRemove.isEmpty()) {
            User user = User.getCurrentUser();
            if (user != null) {
                user.removeLoan(loanNameToRemove);
                loadChart(user);
                removalField.clear();
            }
        } else {
            showError("Please enter the name of the loan to remove.");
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