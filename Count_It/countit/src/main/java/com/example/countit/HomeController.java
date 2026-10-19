package com.example.countit;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class HomeController {

    @FXML
    private TextField userDisplayField;

    @FXML
    public void initialize() {
        User activeUser = User.getCurrentUser();
        if (activeUser != null && userDisplayField != null) {
            userDisplayField.setText("Welcome, " + activeUser.getUsername());
        }
    }

    @FXML
    private void openSignIn() throws IOException {
        User.logout();
        App.setRoot("primary");
    }

    @FXML
    private void openBudget() throws IOException {
        App.setRoot("budgetpage");
    }

    @FXML
    private void openLoans() throws IOException {
        App.setRoot("loanspage");
    }

    @FXML
    private void openExpenditure() throws IOException {
        App.setRoot("expenditurepage");
    }

    @FXML
    private void openCreditScore() throws IOException {
        App.setRoot("creditscorepage");
    }

    @FXML
    private void openInvestments() throws IOException {
        App.setRoot("investmentspage");
    }

    @FXML
    private void openSubscriptions() throws IOException {
        App.setRoot("subscriptionspage");
    }

    @FXML
    private void openUserSettings() throws IOException {
        App.setRoot("usersettingspage");
    }

    @FXML
    private void openPremium() throws IOException {
        App.setRoot("buypremiumpage");
    }
}