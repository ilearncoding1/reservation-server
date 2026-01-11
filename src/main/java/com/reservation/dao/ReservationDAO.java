package com.reservation.dao;

import com.reservation.model.Reservation;
import com.reservation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Reservation operations
 */
public class ReservationDAO {

    // Create a new reservation
    public boolean creer(Reservation reservation) {
        // First check for conflicts
        if (hasConflict(reservation)) {
            return false;
        }
        
        String sql = "INSERT INTO reservations (salle_id, utilisateur_id, date_reservation, heure_debut, heure_fin, statut, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, reservation.getSalleId());
            stmt.setInt(2, reservation.getUtilisateurId());
            stmt.setDate(3, reservation.getDateReservation());
            stmt.setTime(4, reservation.getHeureDebut());
            stmt.setTime(5, reservation.getHeureFin());
            stmt.setString(6, reservation.getStatut());
            stmt.setString(7, reservation.getDescription());
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    reservation.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check for reservation conflicts
    public boolean hasConflict(Reservation reservation) {
        String sql = "SELECT COUNT(*) FROM reservations WHERE salle_id = ? AND date_reservation = ? " +
                     "AND statut != 'ANNULEE' AND ((heure_debut < ? AND heure_fin > ?) OR " +
                     "(heure_debut < ? AND heure_fin > ?) OR (heure_debut >= ? AND heure_fin <= ?))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reservation.getSalleId());
            stmt.setDate(2, reservation.getDateReservation());
            stmt.setTime(3, reservation.getHeureFin());
            stmt.setTime(4, reservation.getHeureDebut());
            stmt.setTime(5, reservation.getHeureFin());
            stmt.setTime(6, reservation.getHeureDebut());
            stmt.setTime(7, reservation.getHeureDebut());
            stmt.setTime(8, reservation.getHeureFin());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true; // Assume conflict on error for safety
    }

    // Get reservation by ID
    public Reservation trouverParId(int id) {
        String sql = "SELECT * FROM reservations WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToReservation(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all reservations
    public List<Reservation> trouverToutes() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY date_reservation, heure_debut";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    // Get reservations by user
    public List<Reservation> trouverParUtilisateur(int utilisateurId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE utilisateur_id = ? ORDER BY date_reservation, heure_debut";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, utilisateurId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    // Get reservations by room
    public List<Reservation> trouverParSalle(int salleId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE salle_id = ? ORDER BY date_reservation, heure_debut";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, salleId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    // Get reservations by date
    public List<Reservation> trouverParDate(Date date) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE date_reservation = ? ORDER BY heure_debut";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, date);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    // Get reservations by room and date
    public List<Reservation> trouverParSalleEtDate(int salleId, Date date) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE salle_id = ? AND date_reservation = ? AND statut != 'ANNULEE' ORDER BY heure_debut";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, salleId);
            stmt.setDate(2, date);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    // Update reservation
    public boolean mettreAJour(Reservation reservation) {
        String sql = "UPDATE reservations SET salle_id = ?, utilisateur_id = ?, date_reservation = ?, " +
                     "heure_debut = ?, heure_fin = ?, statut = ?, description = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reservation.getSalleId());
            stmt.setInt(2, reservation.getUtilisateurId());
            stmt.setDate(3, reservation.getDateReservation());
            stmt.setTime(4, reservation.getHeureDebut());
            stmt.setTime(5, reservation.getHeureFin());
            stmt.setString(6, reservation.getStatut());
            stmt.setString(7, reservation.getDescription());
            stmt.setInt(8, reservation.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cancel reservation
    public boolean annuler(int id) {
        String sql = "UPDATE reservations SET statut = 'ANNULEE' WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Delete reservation
    public boolean supprimer(int id) {
        String sql = "DELETE FROM reservations WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to map ResultSet to Reservation object
    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        return new Reservation(
            rs.getInt("id"),
            rs.getInt("salle_id"),
            rs.getInt("utilisateur_id"),
            rs.getDate("date_reservation"),
            rs.getTime("heure_debut"),
            rs.getTime("heure_fin"),
            rs.getString("statut"),
            rs.getString("description")
        );
    }
}
