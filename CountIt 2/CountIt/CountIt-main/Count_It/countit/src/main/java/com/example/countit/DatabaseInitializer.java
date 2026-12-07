package com.example.countit;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize(Database database) throws SQLException {
        try (Connection conn = database.getConnection();
             Statement st = conn.createStatement()) {

            // Create Users table for authentication and password recovery
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    security_answer TEXT
                )
            """);

            // Create Budgets table linked to users
            st.execute("""
                CREATE TABLE IF NOT EXISTS budgets (
                    budget_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    category TEXT NOT NULL,
                    amount REAL NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(user_id)
                )
            """);

            // Create Expenditures table for expense tracking
            st.execute("""
                CREATE TABLE IF NOT EXISTS expenditures (
                    expenditure_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    category TEXT NOT NULL,
                    amount REAL NOT NULL,
                    date TEXT NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(user_id)
                )
            """);

            // Create Investments table linked to users
            st.execute("""
                CREATE TABLE IF NOT EXISTS investments (
                    investment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    shares REAL NOT NULL,
                    price REAL NOT NULL,
                    invested REAL NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(user_id)
                )
            """);

            ensureSecurityAnswerColumn(st);
        }
    }

    private static void ensureSecurityAnswerColumn(Statement st) throws SQLException {
        boolean hasColumn = false;
        try (ResultSet rs = st.executeQuery("PRAGMA table_info(users);")) {
            while (rs.next()) {
                if ("security_answer".equalsIgnoreCase(rs.getString("name"))) {
                    hasColumn = true;
                    break;
                }
            }
        }
        if (!hasColumn) {
            st.execute("ALTER TABLE users ADD COLUMN security_answer TEXT;");
        }
    }
}