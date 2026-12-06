package com.example.countit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private final String jdbcUrl;

    public Database(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        createNewTables();
    }

    public static Database production() {
        return new Database("jdbc:sqlite:countit.db");
    }

    public Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(jdbcUrl);
        c.createStatement().execute("PRAGMA foreign_keys = ON");
        return c;
    }

    private void createNewTables() {
        try (Connection c = getConnection();
             Statement stmt = c.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                         "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "username TEXT UNIQUE NOT NULL, " +
                         "password TEXT NOT NULL, " +
                         "security_answer TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS budgets (" +
                         "user_id INTEGER, " +
                         "category TEXT, " +
                         "amount REAL, " +
                         "PRIMARY KEY (user_id, category))");

            stmt.execute("CREATE TABLE IF NOT EXISTS credit_data (" +
                         "user_id INTEGER, " +
                         "field TEXT, " +
                         "value REAL, " +
                         "PRIMARY KEY (user_id, field))");

            // Loans table for persistent storage
            stmt.execute("CREATE TABLE IF NOT EXISTS loans (" +
                         "loan_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "user_id INTEGER, " +
                         "loan_name TEXT, " +
                         "loan_amount REAL, " +
                         "loan_rate REAL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS subscriptions (" +
                         "subscription_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "user_id INTEGER, " +
                         "subscription_name TEXT, " +
                         "subscription_amount REAL)");

            boolean hasSecurityAnswer = false;
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(users);")) {
                while (rs.next()) {
                    if ("security_answer".equalsIgnoreCase(rs.getString("name"))) {
                        hasSecurityAnswer = true;
                        break;
                    }
                }
            }
            if (!hasSecurityAnswer) {
                stmt.execute("ALTER TABLE users ADD COLUMN security_answer TEXT;");
            }

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}