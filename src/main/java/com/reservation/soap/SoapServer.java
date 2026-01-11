package com.reservation.soap;

import javax.xml.ws.Endpoint;

/**
 * SOAP Server using JAX-WS
 */
public class SoapServer {

    public static final String SOAP_URL = "http://localhost:8081/reservation";

    public static void main(String[] args) {
        // Publish the SOAP web service
        Endpoint endpoint = Endpoint.publish(SOAP_URL, new ReservationServiceImpl());
        
        System.out.println("==============================================");
        System.out.println("SOAP Server started at " + SOAP_URL);
        System.out.println("WSDL available at " + SOAP_URL + "?wsdl");
        System.out.println("==============================================");
        System.out.println("Available operations:");
        System.out.println("  - creerReservation(salleId, utilisateurId, date, heureDebut, heureFin, description)");
        System.out.println("  - annulerReservation(reservationId)");
        System.out.println("  - consulterReservation(reservationId)");
        System.out.println("  - consulterReservationsUtilisateur(utilisateurId)");
        System.out.println("  - consulterReservationsSalle(salleId)");
        System.out.println("  - verifierDisponibilite(salleId, date, heureDebut, heureFin)");
        System.out.println("  - inscrireUtilisateur(nom, prenom, email, motDePasse)");
        System.out.println("  - authentifierUtilisateur(email, motDePasse)");
        System.out.println("==============================================");
        System.out.println("Server is running... Press Ctrl+C to stop.");
    }
}
