package com.reservation.dao;

import com.reservation.model.Salle;
import com.reservation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Salle (Meeting Room) operations
 */
public class SalleDAO {

    // Create a new room
    public boolean creer(Salle salle) {
        String sql = "INSERT INTO salles (nom, type, capacite, equipements, disponible) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, salle.getNom());
            stmt.setString(2, salle.getType());
            stmt.setInt(3, salle.getCapacite());
            stmt.setString(4, salle.getEquipements());
            stmt.setBoolean(5, salle.isDisponible());
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    salle.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get room by ID
    public Salle trouverParId(int id) {
        String sql = "SELECT * FROM salles WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToSalle(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all rooms
    public List<Salle> trouverToutes() {
        List<Salle> salles = new ArrayList<>();
        String sql = "SELECT * FROM salles";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                salles.add(mapResultSetToSalle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salles;
    }

    // Get rooms by type
    public List<Salle> trouverParType(String type) {
        List<Salle> salles = new ArrayList<>();
        String sql = "SELECT * FROM salles WHERE type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                salles.add(mapResultSetToSalle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salles;
    }

    // Get available rooms
    public List<Salle> trouverDisponibles() {
        List<Salle> salles = new ArrayList<>();
        String sql = "SELECT * FROM salles WHERE disponible = true";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                salles.add(mapResultSetToSalle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salles;
    }

    // Update room
    public boolean mettreAJour(Salle salle) {
        String sql = "UPDATE salles SET nom = ?, type = ?, capacite = ?, equipements = ?, disponible = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, salle.getNom());
            stmt.setString(2, salle.getType());
            stmt.setInt(3, salle.getCapacite());
            stmt.setString(4, salle.getEquipements());
            stmt.setBoolean(5, salle.isDisponible());
            stmt.setInt(6, salle.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Delete room
    public boolean supprimer(int id) {
        String sql = "DELETE FROM salles WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to map ResultSet to Salle object
    private Salle mapResultSetToSalle(ResultSet rs) throws SQLException {
        return new Salle(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("type"),
            rs.getInt("capacite"),
            rs.getString("equipements"),
            rs.getBoolean("disponible")
        );
    }
}
