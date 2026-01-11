package com.reservation.soap;

import com.reservation.model.Reservation;
import com.reservation.model.Utilisateur;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.util.List;

/**
 * SOAP Web Service Interface for Reservation operations
 */
@WebService
public interface ReservationService {

    @WebMethod
    Reservation creerReservation(
        @WebParam(name = "salleId") int salleId,
        @WebParam(name = "utilisateurId") int utilisateurId,
        @WebParam(name = "dateReservation") String dateReservation,
        @WebParam(name = "heureDebut") String heureDebut,
        @WebParam(name = "heureFin") String heureFin,
        @WebParam(name = "description") String description
    );

    @WebMethod
    boolean annulerReservation(@WebParam(name = "reservationId") int reservationId);

    @WebMethod
    Reservation consulterReservation(@WebParam(name = "reservationId") int reservationId);

    @WebMethod
    List<Reservation> consulterReservationsUtilisateur(@WebParam(name = "utilisateurId") int utilisateurId);

    @WebMethod
    List<Reservation> consulterReservationsSalle(@WebParam(name = "salleId") int salleId);

    @WebMethod
    boolean verifierDisponibilite(
        @WebParam(name = "salleId") int salleId,
        @WebParam(name = "dateReservation") String dateReservation,
        @WebParam(name = "heureDebut") String heureDebut,
        @WebParam(name = "heureFin") String heureFin
    );

    @WebMethod
    Utilisateur inscrireUtilisateur(
        @WebParam(name = "nom") String nom,
        @WebParam(name = "prenom") String prenom,
        @WebParam(name = "email") String email,
        @WebParam(name = "motDePasse") String motDePasse
    );

    @WebMethod
    Utilisateur authentifierUtilisateur(
        @WebParam(name = "email") String email,
        @WebParam(name = "motDePasse") String motDePasse
    );
}
