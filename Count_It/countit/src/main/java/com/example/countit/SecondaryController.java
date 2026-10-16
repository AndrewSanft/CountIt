 package com.example.countit;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SecondaryController {

    @FXML
    private Label messageLabel;

    @FXML
    private TextField usernameDisplayField;

    // Method to set the success message and user's name
    public void setLoggedInUser(String username) {
        if (messageLabel != null) {
            messageLabel.setText("Successful log in!");
        }
        if (usernameDisplayField != null) {
            usernameDisplayField.setText(username);
        }
    }

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}