package com.example.countit;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class Changepass {

    @FXML private TextField currentUsernameField;
    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private PasswordField deleteConfirmPasswordField;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        User user = User.getCurrentUser();
        if (user != null && currentUsernameField != null) {
            currentUsernameField.setText(user.getUsername());
        }
        if (statusLabel != null) {
            statusLabel.setText("");
        }
    }

    @FXML
    private void changeUsername() {
        User user = User.getCurrentUser();
        if (user == null) {
            setStatus("No active user found.", Color.RED);
            return;
        }

        String newName = newUsernameField != null ? newUsernameField.getText().trim() : "";
        if (newName.isEmpty()) {
            setStatus("New username cannot be empty.", Color.RED);
            return;
        }

        boolean success = user.updateUsername(newName);
        if (success) {
            if (currentUsernameField != null) {
                currentUsernameField.setText(user.getUsername());
            }
            if (newUsernameField != null) {
                newUsernameField.clear();
            }
            setStatus("successfully changed username", Color.GREEN);
        } else {
            setStatus("Failed to update username.", Color.RED);
        }
    }

    @FXML
    private void changePassword() {
        User user = User.getCurrentUser();
        if (user == null) {
            setStatus("No active user found.", Color.RED);
            return;
        }

        String pass1 = newPasswordField != null ? newPasswordField.getText() : "";
        String pass2 = confirmPasswordField != null ? confirmPasswordField.getText() : "";

        if (!pass1.isEmpty() && pass1.equals(pass2)) {
            boolean success = user.updatePassword(pass1);
            if (success) {
                if (newPasswordField != null) newPasswordField.clear();
                if (confirmPasswordField != null) confirmPasswordField.clear();
                setStatus("successfully changed password", Color.GREEN);
            } else {
                setStatus("Failed to update password.", Color.RED);
            }
        } else {
            setStatus("Passwords do not match or are empty.", Color.RED);
        }
    }

    @FXML
    private void deleteAccount() throws IOException {
        User user = User.getCurrentUser();
        if (user == null) {
            setStatus("No active user found.", Color.RED);
            return;
        }

        String enteredPassword = deleteConfirmPasswordField != null ? deleteConfirmPasswordField.getText() : "";

        // Verify password directly against the database using user_id
        if (verifyPassword(user.getUserId(), enteredPassword)) {
            boolean success = user.deleteAccount();
            if (success) {
                System.out.println("successfully deleted account");
                App.setRoot("primary"); // Sends them back to primary.fxml
            } else {
                setStatus("Failed to delete account from database.", Color.RED);
            }
        } else {
            setStatus("Incorrect password. Account not deleted.", Color.RED);
        }
    }

    // Helper to verify the password directly using SQLite without modifying User.java
    private boolean verifyPassword(int userId, String password) {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND password = ?";
        try (Connection conn = Database.production().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }

    private void setStatus(String message, Color color) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            statusLabel.setTextFill(color);
        }
    }
}