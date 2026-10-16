package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void openDashboard() throws IOException {
        App.setRoot("dashboardpage");
    }

    @FXML
private void showSignUp() throws IOException {
    App.setRoot("registerpage");
}


}
