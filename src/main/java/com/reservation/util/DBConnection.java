package com.reservation.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    // MySQL connection settings for phpMyAdmin (XAMPP/WAMP)
    private static final String URL = 
            "jdbc:mysql://localhost:3306/reservation_salles?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Empty for default XAMPP/WAMP setup

    public static Connection getConnection() {
        try {
            // Explicitly load the MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found! Make sure mysql-connector-j is in your classpath.");
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // Test the connection
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
