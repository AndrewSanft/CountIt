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
            for (User.Loan item : user.loanList) {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(item.getLoanName());
                double curLoanAmount = item.getLoanAmount();
                double nextPaymentDue = curLoanAmount * item.getLoanRate();
                series.getData().add(new XYChart.Data<>("Placeholder1", curLoanAmount));
                series.getData().add(new XYChart.Data<>("Placeholder2", nextPaymentDue));

                loansBarGraph.getData().add(series);
            }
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
        if (!newLoanAmountSTR.isEmpty()) {
            newLoanAmount = Double.parseDouble(newLoanAmountSTR);
        }
        if (!newLoanRateSTR.isEmpty()) {
            newLoanRate = Float.parseFloat(newLoanRateSTR);
        }
        if (!newLoanNameSTR.isEmpty()) {
            newLoanName = newLoanNameSTR;
        }
        User user = User.getCurrentUser();
        user.addLoan(newLoanAmount, newLoanRate, newLoanName);
        loadChart(user);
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