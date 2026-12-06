package com.example.countit;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class forgot {

    @FXML private TextField usernameField;
    @FXML private TextField securityAnswerField;
    @FXML private Label statusLabel;

    @FXML
    private void handleRetrievePassword() {
        String username = usernameField != null ? usernameField.getText().trim() : "";
        String enteredAnswer = securityAnswerField != null
                ? securityAnswerField.getText().trim().replaceAll("\\s+", " ").toLowerCase()
                : "";

        if (username.isEmpty()) {
            setStatus("Please enter a username.", Color.RED);
            return;
        }

        if (enteredAnswer.isEmpty()) {
            setStatus("Please enter your security answer.", Color.RED);
            return;
        }

        String sql = "SELECT password, security_answer FROM users WHERE username = ? COLLATE NOCASE";
        try (Connection conn = Database.production().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String password = rs.getString("password");
                    String savedAnswer = rs.getString("security_answer");

                    if (savedAnswer == null || savedAnswer.trim().isEmpty()) {
                        setStatus("No security answer is saved for this account.", Color.RED);
                        return;
                    }

                    String normalizedSaved = savedAnswer.trim().replaceAll("\\s+", " ").toLowerCase();
                    if (!normalizedSaved.equals(enteredAnswer)) {
                        setStatus("Incorrect security answer.", Color.RED);
                        return;
                    }

                    setStatus("Your password is: " + password, Color.GREEN);
                } else {
                    setStatus("Username not found.", Color.RED);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Database error occurred.", Color.RED);
        }
    }

    @FXML
    private void goBackToLogin() throws IOException {
        App.setRoot("primary");
    }

    private void setStatus(String message, Color color) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            statusLabel.setTextFill(color);
        }
    }
}