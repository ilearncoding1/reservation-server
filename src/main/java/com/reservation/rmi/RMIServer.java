package com.reservation.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI Server for Reservation system
 */
public class RMIServer {

    public static final int RMI_PORT = 1099;
    public static final String SERVICE_NAME = "ReservationService";

    public static void main(String[] args) {
        try {
            // Create and export a remote object
            ReservationRMI service = new ReservationRMIImpl();
            
            // Create RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            
            // Bind the remote object to the registry
            registry.rebind(SERVICE_NAME, service);
            
            System.out.println("==============================================");
            System.out.println("RMI Server started on port " + RMI_PORT);
            System.out.println("Service name: " + SERVICE_NAME);
            System.out.println("==============================================");
            System.out.println("Available remote methods:");
            System.out.println("  - creerReservation(salleId, utilisateurId, date, heureDebut, heureFin, description)");
            System.out.println("  - annulerReservation(reservationId)");
            System.out.println("  - consulterReservation(reservationId)");
            System.out.println("  - consulterReservationsUtilisateur(utilisateurId)");
            System.out.println("  - consulterToutesReservations()");
            System.out.println("  - consulterToutesSalles()");
            System.out.println("  - consulterSallesDisponibles()");
            System.out.println("  - consulterSalle(salleId)");
            System.out.println("  - verifierDisponibilite(salleId, date, heureDebut, heureFin)");
            System.out.println("  - consulterReservationsSalleDate(salleId, date)");
            System.out.println("==============================================");
            System.out.println("Server is running... Press Ctrl+C to stop.");
            
        } catch (Exception e) {
            System.err.println("RMI Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
