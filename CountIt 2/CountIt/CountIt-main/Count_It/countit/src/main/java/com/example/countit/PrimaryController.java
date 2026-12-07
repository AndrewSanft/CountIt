package com.example.countit;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PrimaryController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void openDashboard(ActionEvent event) {
        String username = usernameField != null ? usernameField.getText().trim() : "";
        String password = passwordField != null ? passwordField.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            if (User.authenticateUser(username, password)) {
                App.setRoot("dashboardpage");
            } else {
                showError("Invalid username or password!");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading dashboard.");
        }
    }

    @FXML
    private void showSignUp(ActionEvent event) {
        try {
            App.setRoot("registerpage");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading registration page.");
        }
    }

    @FXML
    public void switchToForgot(ActionEvent event) {
        try {
            App.setRoot("changepass");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not open forgot password screen.");
        }
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
        }
    }
}