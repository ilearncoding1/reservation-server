package com.reservation.dao;

import com.reservation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Notification Subscriptions
 * Manages user room notification preferences
 */
public class NotificationSubscriptionDAO {

    /**
     * Initialize the table if it doesn't exist
     */
    public void initTable() {
        String sql = "CREATE TABLE IF NOT EXISTS notification_subscriptions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "utilisateur_id INT NOT NULL, " +
                "salle_id INT NOT NULL, " +
                "date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE KEY unique_subscription (utilisateur_id, salle_id))";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Subscribe a user to room notifications
     */
    public boolean subscribe(int utilisateurId, int salleId) {
        String sql = "INSERT IGNORE INTO notification_subscriptions (utilisateur_id, salle_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            stmt.setInt(2, salleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Unsubscribe a user from room notifications
     */
    public boolean unsubscribe(int utilisateurId, int salleId) {
        String sql = "DELETE FROM notification_subscriptions WHERE utilisateur_id = ? AND salle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            stmt.setInt(2, salleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Check if a user is subscribed to a room
     */
    public boolean isSubscribed(int utilisateurId, int salleId) {
        String sql = "SELECT COUNT(*) FROM notification_subscriptions WHERE utilisateur_id = ? AND salle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            stmt.setInt(2, salleId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get all room IDs a user is subscribed to
     */
    public List<Integer> getSubscribedRooms(int utilisateurId) {
        List<Integer> roomIds = new ArrayList<>();
        String sql = "SELECT salle_id FROM notification_subscriptions WHERE utilisateur_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                roomIds.add(rs.getInt("salle_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roomIds;
    }

    /**
     * Remove all subscriptions for a user
     */
    public boolean removeAllSubscriptions(int utilisateurId) {
        String sql = "DELETE FROM notification_subscriptions WHERE utilisateur_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            return stmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
