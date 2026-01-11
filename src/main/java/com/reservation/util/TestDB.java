package com.reservation.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        System.out.println("=====================================");
        
        Connection c = DBConnection.getConnection();
        if (c != null) {
            System.out.println("✅ Database connected successfully!");
            try {
                DatabaseMetaData meta = c.getMetaData();
                System.out.println("   Database: " + meta.getDatabaseProductName());
                System.out.println("   Version: " + meta.getDatabaseProductVersion());
                System.out.println("   URL: " + meta.getURL());
                System.out.println("   User: " + meta.getUserName());
                c.close();
                System.out.println("✅ Connection closed properly.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("❌ Database connection failed!");
            System.out.println("   Make sure:");
            System.out.println("   1. MySQL/XAMPP is running");
            System.out.println("   2. Database 'reservation_salles' exists");
            System.out.println("   3. User 'root' has access (no password)");
        }
    }
}
