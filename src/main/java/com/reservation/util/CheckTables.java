package com.reservation.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Check if database tables exist and create them if needed
 */
public class CheckTables {
    public static void main(String[] args) {
        System.out.println("Checking database tables...");
        System.out.println("=====================================");
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                System.out.println("❌ Cannot connect to database");
                return;
            }
            
            Statement stmt = conn.createStatement();
            
            // Check tables
            String[] tables = {"utilisateurs", "salles", "reservations"};
            for (String table : tables) {
                try {
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                    rs.next();
                    int count = rs.getInt(1);
                    System.out.println("✅ Table '" + table + "' exists with " + count + " rows");
                } catch (Exception e) {
                    System.out.println("❌ Table '" + table + "' does NOT exist");
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
