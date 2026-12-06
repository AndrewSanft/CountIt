package com.example.countit;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField passwordField1;

    @FXML
    private Label errorLabel;

    @FXML
    private void registerUser() throws IOException {
        String username = usernameField != null ? usernameField.getText().trim() : "";
        String password = passwordField != null ? passwordField.getText() : "";
        String securityAnswer = passwordField1 != null ? passwordField1.getText().trim() : "";

        if (username.isEmpty() || password.isEmpty() || securityAnswer.isEmpty()) {
            if (errorLabel != null) {
                errorLabel.setText("Username, password, and security answer are required!");
                errorLabel.setVisible(true);
            }
            return;
        }

        if (!password.matches("[A-Za-z0-9!*?#]+")) {
            if (errorLabel != null) {
                errorLabel.setText("Password can only contain letters, numbers and ! * ? #");
                errorLabel.setVisible(true);
            }
            return;
        }

        if (User.registerUser(username, password, securityAnswer)) {
            System.out.println("Account created: " + username);
            App.setRoot("primary");
        } else {
            if (errorLabel != null) {
                errorLabel.setText("Username taken or invalid fields!");
                errorLabel.setVisible(true);
            }
        }
    }

    @FXML
    private void backToLogin() throws IOException {
        App.setRoot("primary");
    }
}