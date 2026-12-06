package com.example.countit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class User {

    private static final Database DB = Database.production();
    private static User currentUser;

    private int userId;
    private String username;
    private String password;
    private String securityAnswer;

    public static class Loan {
        private String loanName;
        private double loanAmount;
        private float loanRate;

        public Loan(String loanName, double loanAmount, float loanRate) {
            this.loanName = loanName;
            this.loanAmount = loanAmount;
            this.loanRate = loanRate;
        }

        public String getLoanName() { return loanName; }
        public double getLoanAmount() { return loanAmount; }
        public float getLoanRate() { return loanRate; }
    }

    public static class Subscription {
        private String subscriptionName;
        private double subscriptionAmount;

        public Subscription(String subscriptionName, double subscriptionAmount) {
            this.subscriptionName = subscriptionName;
            this.subscriptionAmount = subscriptionAmount;
        }

        public String getSubscriptionName() { return subscriptionName; }
        public double getSubscriptionAmount() { return subscriptionAmount; }
    }

    public User(int userId, String username, String password) {
        this(userId, username, password, null);
    }

    public User(int userId, String username, String password, String securityAnswer) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.securityAnswer = securityAnswer;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public static boolean registerUser(String username, String password) {
        return registerUser(username, password, null);
    }

    public static boolean registerUser(String username, String password, String securityAnswer) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }

        String name = username.trim();
        String normalizedAnswer = (securityAnswer != null && !securityAnswer.trim().isEmpty())
                ? securityAnswer.trim().toLowerCase()
                : null;

        try (Connection conn = DB.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT 1 FROM users WHERE username = ? COLLATE NOCASE")) {
                check.setString(1, name);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO users (username, password, security_answer) VALUES (?, ?, ?)")) {
                insert.setString(1, name);
                insert.setString(2, password);
                insert.setString(3, normalizedAnswer);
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

        String sql = "SELECT user_id, username, password, security_answer FROM users WHERE username = ? COLLATE NOCASE";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("password").equals(password)) {
                    currentUser = new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("security_answer")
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

    // ==========================================
    // NEW: Account Management (Update & Delete)
    // ==========================================

    public boolean updateUsername(String newUsername) {
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE users SET username = ? WHERE user_id = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newUsername.trim());
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                this.username = newUsername.trim();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePassword(String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                this.password = newPassword;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteAccount() {
        // Every table that holds per-user rows. These must be emptied BEFORE the users row is
        // removed, because foreign keys are ON (investments has FOREIGN KEY ... REFERENCES users).
        String[] childTables = {"budgets", "credit_data", "expenditures", "loans", "subscriptions", "investments"};

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);   // all-or-nothing: never leave a half-deleted account
            try {
                for (String table : childTables) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + table + " WHERE user_id = ?")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                }
                // Finally delete the user account row
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    if (ps.executeUpdate() > 0) {
                        conn.commit();
                        currentUser = null;
                        return true;
                    }
                }
                conn.rollback();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==========================================
    // Existing Methods (Loans, Budgets, Credit)
    // ==========================================

    public List<Loan> getLoans() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT loan_name, loan_amount, loan_rate FROM loans WHERE user_id = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(new Loan(
                        rs.getString("loan_name"),
                        rs.getDouble("loan_amount"),
                        rs.getFloat("loan_rate")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }

    public void addLoan(double amount, float rate, String name) {
        String sql = "INSERT INTO loans (user_id, loan_name, loan_amount, loan_rate) VALUES (?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setDouble(3, amount);
            ps.setFloat(4, rate);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeLoan(String name) {
        String sql = "DELETE FROM loans WHERE user_id = ? AND loan_name = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Subscription> getSubscriptions() {
        List<Subscription> subscriptions = new ArrayList<>();
        String sql = "SELECT subscription_name, subscription_amount FROM subscriptions WHERE user_id = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subscriptions.add(new Subscription(
                        rs.getString("subscription_name"),
                        rs.getDouble("subscription_amount")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return subscriptions;
    }

    public void addSubscription(String name, double amount) {
        String sql = "INSERT INTO subscriptions (user_id, subscription_name, subscription_amount) VALUES (?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeSubscription(String name) {
        String sql = "DELETE FROM subscriptions WHERE user_id = ? AND subscription_name = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveBudget(String category, double amount) {
        try (Connection conn = DB.getConnection()) {
            try (PreparedStatement update = conn.prepareStatement(
                    "UPDATE budgets SET amount = ? WHERE user_id = ? AND category = ?")) {
                update.setDouble(1, amount);
                update.setInt(2, userId);
                update.setString(3, category);
                if (update.executeUpdate() > 0) {
                    return;
                }
            }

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

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getSecurityAnswer() { return securityAnswer; }
}