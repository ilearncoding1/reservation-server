package com.reservation.rmi;

import com.reservation.dao.ReservationDAO;
import com.reservation.dao.SalleDAO;
import com.reservation.model.Reservation;
import com.reservation.model.Salle;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * RMI Implementation for Reservation operations
 */
public class ReservationRMIImpl extends UnicastRemoteObject implements ReservationRMI {

    private static final long serialVersionUID = 1L;
    private ReservationDAO reservationDAO;
    private SalleDAO salleDAO;

    public ReservationRMIImpl() throws RemoteException {
        super();
        this.reservationDAO = new ReservationDAO();
        this.salleDAO = new SalleDAO();
    }

    @Override
    public Reservation creerReservation(int salleId, int utilisateurId, String dateReservation,
                                         String heureDebut, String heureFin, String description) throws RemoteException {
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
                System.out.println("[RMI] Conflit de réservation détecté!");
                return null;
            }

            if (reservationDAO.creer(reservation)) {
                System.out.println("[RMI] Réservation créée: " + reservation);
                return reservation;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erreur lors de la création de la réservation", e);
        }
        return null;
    }

    @Override
    public boolean annulerReservation(int reservationId) throws RemoteException {
        boolean result = reservationDAO.annuler(reservationId);
        System.out.println("[RMI] Annulation réservation " + reservationId + ": " + (result ? "succès" : "échec"));
        return result;
    }

    @Override
    public Reservation consulterReservation(int reservationId) throws RemoteException {
        return reservationDAO.trouverParId(reservationId);
    }

    @Override
    public List<Reservation> consulterReservationsUtilisateur(int utilisateurId) throws RemoteException {
        return reservationDAO.trouverParUtilisateur(utilisateurId);
    }

    @Override
    public List<Reservation> consulterToutesReservations() throws RemoteException {
        return reservationDAO.trouverToutes();
    }

    @Override
    public List<Salle> consulterToutesSalles() throws RemoteException {
        return salleDAO.trouverToutes();
    }

    @Override
    public List<Salle> consulterSallesDisponibles() throws RemoteException {
        return salleDAO.trouverDisponibles();
    }

    @Override
    public Salle consulterSalle(int salleId) throws RemoteException {
        return salleDAO.trouverParId(salleId);
    }

    @Override
    public boolean verifierDisponibilite(int salleId, String dateReservation,
                                          String heureDebut, String heureFin) throws RemoteException {
        try {
            Reservation testReservation = new Reservation();
            testReservation.setSalleId(salleId);
            testReservation.setDateReservation(Date.valueOf(dateReservation));
            testReservation.setHeureDebut(Time.valueOf(heureDebut + ":00"));
            testReservation.setHeureFin(Time.valueOf(heureFin + ":00"));

            return !reservationDAO.hasConflict(testReservation);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erreur lors de la vérification de disponibilité", e);
        }
    }

    @Override
    public List<Reservation> consulterReservationsSalleDate(int salleId, String date) throws RemoteException {
        try {
            return reservationDAO.trouverParSalleEtDate(salleId, Date.valueOf(date));
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erreur lors de la consultation des réservations", e);
        }
    }
}
