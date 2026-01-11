package com.reservation.soap;

import com.reservation.dao.ReservationDAO;
import com.reservation.dao.UtilisateurDAO;
import com.reservation.model.Reservation;
import com.reservation.model.Utilisateur;

import javax.jws.WebService;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * SOAP Web Service Implementation for Reservation operations
 */
@WebService(endpointInterface = "com.reservation.soap.ReservationService")
public class ReservationServiceImpl implements ReservationService {

    private ReservationDAO reservationDAO = new ReservationDAO();
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    public Reservation creerReservation(int salleId, int utilisateurId, String dateReservation,
                                         String heureDebut, String heureFin, String description) {
        try {
            Reservation reservation = new Reservation();
            reservation.setSalleId(salleId);
            reservation.setUtilisateurId(utilisateurId);
            reservation.setDateReservation(Date.valueOf(dateReservation)); // Format: yyyy-MM-dd
            reservation.setHeureDebut(Time.valueOf(heureDebut + ":00")); // Format: HH:mm
            reservation.setHeureFin(Time.valueOf(heureFin + ":00"));
            reservation.setStatut("CONFIRMEE");
            reservation.setDescription(description);

            // Check for conflicts
            if (reservationDAO.hasConflict(reservation)) {
                System.out.println("Conflit de réservation détecté!");
                return null;
            }

            if (reservationDAO.creer(reservation)) {
                return reservation;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean annulerReservation(int reservationId) {
        return reservationDAO.annuler(reservationId);
    }

    @Override
    public Reservation consulterReservation(int reservationId) {
        return reservationDAO.trouverParId(reservationId);
    }

    @Override
    public List<Reservation> consulterReservationsUtilisateur(int utilisateurId) {
        return reservationDAO.trouverParUtilisateur(utilisateurId);
    }

    @Override
    public List<Reservation> consulterReservationsSalle(int salleId) {
        return reservationDAO.trouverParSalle(salleId);
    }

    @Override
    public boolean verifierDisponibilite(int salleId, String dateReservation, String heureDebut, String heureFin) {
        try {
            Reservation testReservation = new Reservation();
            testReservation.setSalleId(salleId);
            testReservation.setDateReservation(Date.valueOf(dateReservation));
            testReservation.setHeureDebut(Time.valueOf(heureDebut + ":00"));
            testReservation.setHeureFin(Time.valueOf(heureFin + ":00"));

            return !reservationDAO.hasConflict(testReservation);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Utilisateur inscrireUtilisateur(String nom, String prenom, String email, String motDePasse) {
        // Check if email already exists
        if (utilisateurDAO.trouverParEmail(email) != null) {
            System.out.println("Email déjà utilisé: " + email);
            return null;
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(motDePasse);
        utilisateur.setRole("USER");

        if (utilisateurDAO.creer(utilisateur)) {
            utilisateur.setMotDePasse(null); // Don't return password
            return utilisateur;
        }
        return null;
    }

    @Override
    public Utilisateur authentifierUtilisateur(String email, String motDePasse) {
        Utilisateur utilisateur = utilisateurDAO.authentifier(email, motDePasse);
        if (utilisateur != null) {
            utilisateur.setMotDePasse(null); // Don't return password
        }
        return utilisateur;
    }
}
