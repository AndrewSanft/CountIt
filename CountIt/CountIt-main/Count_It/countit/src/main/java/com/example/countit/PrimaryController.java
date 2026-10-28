
package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PrimaryController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void openDashboard() throws IOException {

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (User.authenticateUser(username, password)) {
            App.setRoot("dashboardpage");
        } else {
            if (errorLabel != null) {
                errorLabel.setText("Invalid username or password!");
                errorLabel.setVisible(true);
            }
        }
    }

    @FXML
    private void showSignUp() throws IOException {
        App.setRoot("registerpage");
    }
}
