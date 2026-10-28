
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
    private Label errorLabel;

    @FXML
    private void registerUser() throws IOException {

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (User.registerUser(username, password)) {

            System.out.println("Account created: " + username);
            App.setRoot("primary");

        } else {
            if (errorLabel != null) {
                errorLabel.setText("Username taken or fields are empty!");
                errorLabel.setVisible(true);
            }
        }
    }

    @FXML
    private void backToLogin() throws IOException {
        App.setRoot("primary");
    }
}
