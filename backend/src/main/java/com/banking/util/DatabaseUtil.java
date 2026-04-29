package com.banking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseUtil {
    private static final String URL = System.getenv().getOrDefault(
            "BANK_DB_URL",
            "jdbc:mysql://localhost:3306/banking_db"
    );
    private static final String USER = System.getenv().getOrDefault("BANK_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("BANK_DB_PASSWORD", "root");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found on the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
