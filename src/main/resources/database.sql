-- ============================================
-- Database Schema for Reservation System
-- ============================================

-- Create database
CREATE DATABASE IF NOT EXISTS reservation_salles;
USE reservation_salles;

-- ============================================
-- Table: utilisateurs (Users)
-- ============================================
CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'USER') DEFAULT 'USER',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Table: salles (Meeting Rooms)
-- ============================================
CREATE TABLE IF NOT EXISTS salles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    type ENUM('PETITE', 'MOYENNE', 'GRANDE') NOT NULL,
    capacite INT NOT NULL,
    equipements TEXT,
    disponible BOOLEAN DEFAULT TRUE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Table: reservations
-- ============================================
CREATE TABLE IF NOT EXISTS reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    salle_id INT NOT NULL,
    utilisateur_id INT NOT NULL,
    date_reservation DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    statut ENUM('CONFIRMEE', 'ANNULEE', 'EN_ATTENTE') DEFAULT 'CONFIRMEE',
    description TEXT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (salle_id) REFERENCES salles(id) ON DELETE CASCADE,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE CASCADE
);

-- ============================================
-- Table: notification_subscriptions (User room notification preferences)
-- ============================================
CREATE TABLE IF NOT EXISTS notification_subscriptions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT NOT NULL,
    salle_id INT NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
    FOREIGN KEY (salle_id) REFERENCES salles(id) ON DELETE CASCADE,
    UNIQUE KEY unique_subscription (utilisateur_id, salle_id)
);

-- Index for faster queries
CREATE INDEX idx_reservations_salle_date ON reservations(salle_id, date_reservation);
CREATE INDEX idx_reservations_utilisateur ON reservations(utilisateur_id);

-- ============================================
-- Sample Data: Users
-- ============================================
INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role) VALUES
('Admin', 'System', 'admin@company.com', 'admin123', 'ADMIN'),
('Dupont', 'Jean', 'jean.dupont@company.com', 'password123', 'USER'),
('Martin', 'Marie', 'marie.martin@company.com', 'password123', 'USER'),
('Bernard', 'Pierre', 'pierre.bernard@company.com', 'password123', 'USER');

-- ============================================
-- Sample Data: Meeting Rooms
-- ============================================
INSERT INTO salles (nom, type, capacite, equipements, disponible) VALUES
('Salle Innovation', 'PETITE', 6, 'tableau_blanc,projecteur', TRUE),
('Salle Créativité', 'PETITE', 4, 'tableau_blanc,projecteur', TRUE),
('Salle Conférence A', 'MOYENNE', 12, 'tableau_blanc,projecteur,videoconference', TRUE),
('Salle Conférence B', 'MOYENNE', 10, 'tableau_blanc,projecteur,videoconference', TRUE),
('Salle Direction', 'GRANDE', 20, 'tableau_blanc,projecteur,videoconference,microphones,ecran', TRUE),
('Amphithéâtre', 'GRANDE', 25, 'tableau_blanc,projecteur,videoconference,microphones,ecran', TRUE);

-- ============================================
-- Sample Data: Reservations
-- ============================================
INSERT INTO reservations (salle_id, utilisateur_id, date_reservation, heure_debut, heure_fin, statut, description) VALUES
(1, 2, CURDATE(), '09:00:00', '10:00:00', 'CONFIRMEE', 'Réunion équipe marketing'),
(1, 3, CURDATE(), '14:00:00', '15:30:00', 'CONFIRMEE', 'Point projet X'),
(3, 2, CURDATE(), '10:00:00', '12:00:00', 'CONFIRMEE', 'Présentation client'),
(5, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '11:00:00', 'CONFIRMEE', 'Comité de direction');

-- ============================================
-- Useful Views
-- ============================================

-- View: Reservations with room and user details
CREATE OR REPLACE VIEW v_reservations_details AS
SELECT 
    r.id as reservation_id,
    r.date_reservation,
    r.heure_debut,
    r.heure_fin,
    r.statut,
    r.description,
    s.id as salle_id,
    s.nom as salle_nom,
    s.type as salle_type,
    s.capacite as salle_capacite,
    u.id as utilisateur_id,
    CONCAT(u.prenom, ' ', u.nom) as utilisateur_nom,
    u.email as utilisateur_email
FROM reservations r
JOIN salles s ON r.salle_id = s.id
JOIN utilisateurs u ON r.utilisateur_id = u.id;

-- View: Today's reservations
CREATE OR REPLACE VIEW v_reservations_aujourdhui AS
SELECT * FROM v_reservations_details
WHERE date_reservation = CURDATE()
ORDER BY heure_debut;

-- ============================================
-- Stored Procedures
-- ============================================

-- Check if a room is available for a time slot
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_check_disponibilite(
    IN p_salle_id INT,
    IN p_date DATE,
    IN p_heure_debut TIME,
    IN p_heure_fin TIME,
    OUT p_disponible BOOLEAN
)
BEGIN
    DECLARE conflict_count INT;
    
    SELECT COUNT(*) INTO conflict_count
    FROM reservations
    WHERE salle_id = p_salle_id
      AND date_reservation = p_date
      AND statut != 'ANNULEE'
      AND ((heure_debut < p_heure_fin AND heure_fin > p_heure_debut));
    
    SET p_disponible = (conflict_count = 0);
END //
DELIMITER ;

-- Get available time slots for a room on a given date
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_get_creneaux_disponibles(
    IN p_salle_id INT,
    IN p_date DATE
)
BEGIN
    SELECT 
        heure_debut,
        heure_fin,
        description
    FROM reservations
    WHERE salle_id = p_salle_id
      AND date_reservation = p_date
      AND statut != 'ANNULEE'
    ORDER BY heure_debut;
END //
DELIMITER ;

-- ============================================
-- End of Schema
-- ============================================
