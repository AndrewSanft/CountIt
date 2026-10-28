package com.example.countit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private final String jdbcUrl;

    public Database(String jdbcUrl) { 
        this.jdbcUrl = jdbcUrl; 
    }

    // Connects to your local CountIt database file
    public static Database production() { 
        return new Database("jdbc:sqlite:countit.db"); 
    }

    public Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(jdbcUrl);
        c.createStatement().execute("PRAGMA foreign_keys = ON");
        return c;
    }
}