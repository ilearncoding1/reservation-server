package com.reservation.model;

import java.io.Serializable;

/**
 * Represents a meeting room (Salle)
 * Types: PETITE (4-6), MOYENNE (6-12), GRANDE (12-25)
 */
public class Salle implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String nom;
    private String type; // PETITE, MOYENNE, GRANDE
    private int capacite;
    private String equipements; // Comma-separated: "tableau_blanc,projecteur,videoconference,microphones,ecran"
    private boolean disponible;

    public Salle() {}

    public Salle(int id, String nom, String type, int capacite, String equipements, boolean disponible) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.capacite = capacite;
        this.equipements = equipements;
        this.disponible = disponible;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public String getEquipements() { return equipements; }
    public void setEquipements(String equipements) { this.equipements = equipements; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return "Salle{id=" + id + ", nom='" + nom + "', type='" + type + 
               "', capacite=" + capacite + ", equipements='" + equipements + "', disponible=" + disponible + "}";
    }
}
