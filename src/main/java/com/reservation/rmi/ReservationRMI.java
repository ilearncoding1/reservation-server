package com.reservation.rmi;

import com.reservation.model.Reservation;
import com.reservation.model.Salle;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * RMI Interface for Reservation operations
 */
public interface ReservationRMI extends Remote {

    // Reservation operations
    Reservation creerReservation(int salleId, int utilisateurId, String dateReservation,
                                  String heureDebut, String heureFin, String description) throws RemoteException;

    boolean annulerReservation(int reservationId) throws RemoteException;

    Reservation consulterReservation(int reservationId) throws RemoteException;

    List<Reservation> consulterReservationsUtilisateur(int utilisateurId) throws RemoteException;

    List<Reservation> consulterToutesReservations() throws RemoteException;

    // Room operations
    List<Salle> consulterToutesSalles() throws RemoteException;

    List<Salle> consulterSallesDisponibles() throws RemoteException;

    Salle consulterSalle(int salleId) throws RemoteException;

    boolean verifierDisponibilite(int salleId, String dateReservation, 
                                   String heureDebut, String heureFin) throws RemoteException;

    List<Reservation> consulterReservationsSalleDate(int salleId, String date) throws RemoteException;
}
