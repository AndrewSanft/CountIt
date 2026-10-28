package com.example.countit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.scene.chart.XYChart;

public class Expenditure {

    private int userId;
    private String category;
    private double amount;
    private String date;

    public Expenditure(int userId, String category, double amount, String date) {
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public static boolean saveHistoricalExpense(int userId, String category, double amount, String dateStr) {
        if (amount <= 0 || category == null || category.trim().isEmpty() || dateStr == null) {
            return false;
        }

        String deleteSql = "DELETE FROM expenditures WHERE user_id = ? AND category = ? AND date = ?";
        String insertSql = "INSERT INTO expenditures (user_id, category, amount, date) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.production().getConnection();
             PreparedStatement delStmt = conn.prepareStatement(deleteSql);
             PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
            
            delStmt.setInt(1, userId);
            delStmt.setString(2, category);
            delStmt.setString(3, dateStr);
            delStmt.executeUpdate();

            insStmt.setInt(1, userId);
            insStmt.setString(2, category);
            insStmt.setDouble(3, amount);
            insStmt.setString(4, dateStr);
            insStmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to save historical expenditure: " + e.getMessage());
            return false;
        }
    }

    public static int getUserIdByUsername(String username) {
        String sql = "SELECT user_id FROM users WHERE username = ?";
        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching user ID: " + e.getMessage());
        }
        return -1;
    }

    public static boolean deleteSingleExpenseCategory(int userId, String categoryName, String dateStr) {
        String sql = "DELETE FROM expenditures WHERE user_id = ? AND category = ? AND date = ?";
        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setString(2, categoryName);
            pstmt.setString(3, dateStr);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.out.println("Failed to delete category: " + e.getMessage());
            return false;
        }
    }

    public static boolean clearUserExpenses(int userId) {
        String sql = "DELETE FROM expenditures WHERE user_id = ?";
        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to clear expenses: " + e.getMessage());
            return false;
        }
    }

    public static class ExpenseReport {
        public XYChart.Series<String, Number> series = new XYChart.Series<>();
        public double totalAmount = 0.0;
        public double averageAmount = 0.0;
    }

    public static ExpenseReport getFilteredReport(int userId, String viewType, String yearFilter) {
        ExpenseReport report = new ExpenseReport();
        report.series.setName(viewType + " Trend");

        String sql = "";

        if (viewType.equals("Weekly")) {
            sql = "SELECT category, SUM(amount) as total FROM expenditures WHERE user_id = ? AND date LIKE ? AND category IN ('Week 1', 'Week 2', 'Week 3', 'Week 4', 'Housing', 'Food') GROUP BY category ORDER BY CASE category WHEN 'Week 1' THEN 1 WHEN 'Week 2' THEN 2 WHEN 'Week 3' THEN 3 WHEN 'Week 4' THEN 4 WHEN 'Housing' THEN 5 WHEN 'Food' THEN 6 ELSE 7 END";
        } else if (viewType.equals("Monthly")) {
            // Fix: Group explicitly by the month substring expression, not table column name
            sql = "SELECT substr(date, 6, 2) as month_val, SUM(amount) as total FROM expenditures WHERE user_id = ? AND date LIKE ? GROUP BY substr(date, 6, 2) ORDER BY month_val ASC";
        } else {
            // Fix: Group explicitly by the year substring expression
            sql = "SELECT substr(date, 1, 4) as year_val, SUM(amount) as total FROM expenditures WHERE user_id = ? GROUP BY substr(date, 1, 4) ORDER BY year_val ASC";
        }

        try (Connection conn = Database.production().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (viewType.equals("Yearly")) {
                pstmt.setInt(1, userId);
            } else {
                pstmt.setInt(1, userId);
                pstmt.setString(2, yearFilter + "%");
            }

            int count = 0;
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String label = viewType.equals("Monthly") ? rs.getString("month_val") : 
                                   viewType.equals("Yearly") ? rs.getString("year_val") : 
                                   rs.getString("category");
                    double amount = rs.getDouble("total");

                    report.series.getData().add(new XYChart.Data<>(label, amount));
                    report.totalAmount += amount;
                    count++;
                }
            }

            if (count > 0) {
                report.averageAmount = report.totalAmount / count;
            }
        } catch (SQLException e) {
            System.out.println("Error loading filtered report: " + e.getMessage());
        }

        return report;
    }
}