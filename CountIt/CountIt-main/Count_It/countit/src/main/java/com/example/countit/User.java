/*package com.example.countit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class User {

    private int userId;
    private String username;
    private String password;

    private static User currentUser;

    private Map<String, Double> budget = new HashMap<>();

    public void saveBudget(String category, double amount) {
        budget.put(category, amount);
    }

    public double getBudget(String category) {
        return budget.getOrDefault(category, 0.0);
    }

    public User(int userId, String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public static boolean registerUser(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean authenticateUser(String username, String password) {
        currentUser = null;

        if (username == null || password == null) {
            return false;
        }

        String sql = "SELECT user_id, username, password FROM users WHERE username = ? AND password = ?";

        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("user_id");
                    currentUser = new User(id, rs.getString("username"), rs.getString("password"));
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Authentication error: " + e.getMessage());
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
}*/
package com.example.countit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User {

    private static final Database DB = Database.production();
    private static User currentUser;

    private int userId;
    private String username;
    private String password;

    public User(int userId, String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ---------- Accounts (users table) ----------

    public static boolean registerUser(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }

        String name = username.trim();

        try (Connection conn = DB.getConnection()) {
            // Check if username already exists (case-insensitive for SQLite)
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT 1 FROM users WHERE username = ? COLLATE NOCASE")) {
                check.setString(1, name);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return false; // User already exists
                    }
                }
            }

            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO users (username, password) VALUES (?, ?)")) {
                insert.setString(1, name);
                insert.setString(2, password);
                insert.executeUpdate();
            }
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean authenticateUser(String username, String password) {
        currentUser = null;

        if (username == null || password == null) {
            return false;
        }

        String sql = "SELECT user_id, username, password FROM users WHERE username = ? COLLATE NOCASE";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, username.trim());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("password").equals(password)) {
                    currentUser = new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                    return true;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    // ---------- Budget (budgets table) ----------

    public void saveBudget(String category, double amount) {
        try (Connection conn = DB.getConnection()) {
            // Try updating the existing budget row first
            try (PreparedStatement update = conn.prepareStatement(
                    "UPDATE budgets SET amount = ? WHERE user_id = ? AND category = ?")) {
                update.setDouble(1, amount);
                update.setInt(2, userId);
                update.setString(3, category);
                if (update.executeUpdate() > 0) {
                    return;
                }
            }

            // Otherwise, insert a new budget row
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO budgets (user_id, category, amount) VALUES (?, ?, ?)")) {
                insert.setInt(1, userId);
                insert.setString(2, category);
                insert.setDouble(3, amount);
                insert.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public double getBudget(String category) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT amount FROM budgets WHERE user_id = ? AND category = ?")) {
            
            ps.setInt(1, userId);
            ps.setString(2, category);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("amount");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // ---------- Credit score answers (credit_data table) ----------

    public void saveCreditData(String key, double value) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT OR REPLACE INTO credit_data (user_id, field, value) VALUES (?, ?, ?)")) {
            
            ps.setInt(1, userId);
            ps.setString(2, key);
            ps.setDouble(3, value);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public double getCreditData(String key) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT value FROM credit_data WHERE user_id = ? AND field = ?")) {
            
            ps.setInt(1, userId);
            ps.setString(2, key);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("value");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public boolean hasCreditData() {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM credit_data WHERE user_id = ? LIMIT 1")) {
            
            ps.setInt(1, userId);
            
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ---------- Getters and Setters ----------

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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