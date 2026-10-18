package com.example.countit;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String password;

    private static final List<User> userList = new ArrayList<>();
    private static User currentUser;

    static {
        // Default test account
        userList.add(new User("admin", "password123"));
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public static boolean registerUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }
        for (User u : userList) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return false; // User already exists
            }
        }
        userList.add(new User(username.trim(), password));
        return true;
    }

    public static boolean authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        for (User u : userList) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.getPassword().equals(password)) {
                currentUser = u;
                return true;
            }
        }
        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "'}";
    }
}
