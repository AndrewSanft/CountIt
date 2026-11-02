package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TextField;

public class LoansController {
    @FXML private TextField amountField;
    @FXML private TextField rateField;
    @FXML private TextField nameField;
    @FXML private TextField removalField;

    @FXML private StackedBarChart<String, Number> loansBarGraph;

    @FXML
    public void initialize() {
        loansBarGraph.setAnimated(false); //hopefully fixes name loading issue
        User user = User.getCurrentUser();
        if (user == null) {
            return;
        }
        loadChart(user);
    }

    @FXML
    public void loadChart(User user) {
        loansBarGraph.getData().clear();
        if (!user.loanList.isEmpty()) {
            XYChart.Series<String, Number> amountBar = new XYChart.Series<>();
            amountBar.setName("Current Loan Amount");
            XYChart.Series<String, Number> paymentDueBar = new XYChart.Series<>();
            paymentDueBar.setName("Next Payment Due");

            for (User.Loan item : user.loanList) {
                String loanName = item.getLoanName();
                double curLoanAmount = item.getLoanAmount();
                double nextPaymentDue = curLoanAmount * item.getLoanRate();
                amountBar.getData().add(new XYChart.Data<>(loanName, (curLoanAmount-nextPaymentDue)));
                paymentDueBar.getData().add(new XYChart.Data<>(loanName, nextPaymentDue));
            }
            loansBarGraph.getData().addAll(paymentDueBar, amountBar);
        }
    }

    @FXML
    public void addLoanPressed() {
        String newLoanAmountSTR = amountField.getText().trim();
        String newLoanRateSTR = rateField.getText().trim();
        String newLoanNameSTR = nameField.getText().trim();
        double newLoanAmount = 0; //default values if user pressed button when empty
        float newLoanRate = 0;
        String newLoanName = "Default";
        if (!newLoanAmountSTR.isEmpty() && !newLoanRateSTR.isEmpty() && !newLoanNameSTR.isEmpty()) {
            newLoanAmount = Math.abs(Double.parseDouble(newLoanAmountSTR));
            newLoanRate = Math.abs(Float.parseFloat(newLoanRateSTR));
            newLoanName = newLoanNameSTR;
            User user = User.getCurrentUser();
            user.addLoan(newLoanAmount, newLoanRate, newLoanName);
            loadChart(user);
        }
    }

    @FXML
    public void removeLoanPressed() {
        String loanNameToRemove = removalField.getText().trim();
        User user = User.getCurrentUser();
        user.removeLoan(loanNameToRemove);
        loadChart(user);
    }
    
    // Return to dashboard (copied from budgetcontroller)
    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}