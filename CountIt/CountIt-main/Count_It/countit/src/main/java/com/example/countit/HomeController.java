

package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;

public class HomeController {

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
    private void openAllTogether() throws IOException {
        App.setRoot("alltogetherpage");
    }

    @FXML
    private void openPremium() throws IOException {
        App.setRoot("buypremiumpage");
    }

    @FXML
    private void logOut() throws IOException {
        User.logout();
        App.setRoot("primary");
    }
}
