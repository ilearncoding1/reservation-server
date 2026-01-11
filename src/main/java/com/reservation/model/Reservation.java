package com.reservation.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;

/**
 * Represents a reservation for a meeting room
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int salleId;
    private int utilisateurId;
    private Date dateReservation;
    private Time heureDebut;
    private Time heureFin;
    private String statut; // CONFIRMEE, ANNULEE, EN_ATTENTE
    private String description;

    public Reservation() {}

    public Reservation(int id, int salleId, int utilisateurId, Date dateReservation, 
                       Time heureDebut, Time heureFin, String statut, String description) {
        this.id = id;
        this.salleId = salleId;
        this.utilisateurId = utilisateurId;
        this.dateReservation = dateReservation;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.statut = statut;
        this.description = description;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSalleId() { return salleId; }
    public void setSalleId(int salleId) { this.salleId = salleId; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }

    public Date getDateReservation() { return dateReservation; }
    public void setDateReservation(Date dateReservation) { this.dateReservation = dateReservation; }

    public Time getHeureDebut() { return heureDebut; }
    public void setHeureDebut(Time heureDebut) { this.heureDebut = heureDebut; }

    public Time getHeureFin() { return heureFin; }
    public void setHeureFin(Time heureFin) { this.heureFin = heureFin; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", salleId=" + salleId + ", utilisateurId=" + utilisateurId +
               ", date=" + dateReservation + ", debut=" + heureDebut + ", fin=" + heureFin +
               ", statut='" + statut + "', description='" + description + "'}";
    }
}
