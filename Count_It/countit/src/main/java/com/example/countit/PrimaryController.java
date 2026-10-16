package com.example.countit;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PrimaryController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private static final List<User> userList = new ArrayList<>();
    private static final String PASSWORD_REGEX = "^[a-zA-Z0-9!*?#]+$";

    static {
        userList.add(new User("admin", "password123!"));
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            setMessage("Please enter both username and password.", true);
            return;
        }

        if (!isValidPassword(password)) {
            setMessage("Password contains invalid characters!", true);
            return;
        }

        User existingUser = findUser(username);
        if (existingUser != null && existingUser.getPassword().equals(password)) {
            setMessage("Login successful!", false);
            try {
                // Load secondary.fxml and get its controller instance
                FXMLLoader loader = new FXMLLoader(App.class.getResource("secondary.fxml"));
                Parent root = loader.load();

                // Get SecondaryController and pass the logged-in username
                SecondaryController secondaryController = loader.getController();
                secondaryController.setLoggedInUser(existingUser.getUsername());

                // Change scene root
                App.getScene().setRoot(root);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            setMessage("Invalid username or password.", true);
        }
    }

    @FXML
    private void handleSignUp() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            setMessage("Username and password cannot be empty.", true);
            return;
        }

        if (!isValidPassword(password)) {
            setMessage("Invalid password! Allowed: letters, numbers, and !*?#", true);
            return;
        }

        if (findUser(username) != null) {
            setMessage("Username already exists.", true);
        } else {
            userList.add(new User(username, password));
            setMessage("Account created successfully!", false);
            passwordField.clear();

            System.out.println("Registered Users List: " + userList);
        }
    }

    private boolean isValidPassword(String password) {
        return password.matches(PASSWORD_REGEX);
    }

    private User findUser(String username) {
        for (User u : userList) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    private void setMessage(String message, boolean isError) {
        if (messageLabel != null) {
            messageLabel.setText(message);
            messageLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        } else {
            System.out.println(message);
        }
    }
}