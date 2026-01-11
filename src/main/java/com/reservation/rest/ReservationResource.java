package com.reservation.rest;

import com.reservation.dao.ReservationDAO;
import com.reservation.model.Reservation;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.Date;
import java.util.List;

/**
 * REST API for Reservation operations
 */
@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    private ReservationDAO reservationDAO = new ReservationDAO();

    // GET all reservations
    @GET
    public Response getAllReservations() {
        List<Reservation> reservations = reservationDAO.trouverToutes();
        return Response.ok(reservations).build();
    }

    // GET reservation by ID
    @GET
    @Path("/{id}")
    public Response getReservationById(@PathParam("id") int id) {
        Reservation reservation = reservationDAO.trouverParId(id);
        if (reservation != null) {
            return Response.ok(reservation).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Réservation non trouvée\"}").build();
    }

    // GET reservations by user
    @GET
    @Path("/utilisateur/{utilisateurId}")
    public Response getReservationsByUser(@PathParam("utilisateurId") int utilisateurId) {
        List<Reservation> reservations = reservationDAO.trouverParUtilisateur(utilisateurId);
        return Response.ok(reservations).build();
    }

    // GET reservations by room
    @GET
    @Path("/salle/{salleId}")
    public Response getReservationsByRoom(@PathParam("salleId") int salleId) {
        List<Reservation> reservations = reservationDAO.trouverParSalle(salleId);
        return Response.ok(reservations).build();
    }

    // GET reservations by date
    @GET
    @Path("/date/{date}")
    public Response getReservationsByDate(@PathParam("date") String dateStr) {
        try {
            Date date = Date.valueOf(dateStr); // Format: yyyy-MM-dd
            List<Reservation> reservations = reservationDAO.trouverParDate(date);
            return Response.ok(reservations).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"Format de date invalide. Utilisez yyyy-MM-dd\"}").build();
        }
    }

    // GET reservations by room and date (check availability)
    @GET
    @Path("/disponibilite/{salleId}/{date}")
    public Response checkAvailability(@PathParam("salleId") int salleId, @PathParam("date") String dateStr) {
        try {
            Date date = Date.valueOf(dateStr);
            List<Reservation> reservations = reservationDAO.trouverParSalleEtDate(salleId, date);
            return Response.ok(reservations).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"Format de date invalide. Utilisez yyyy-MM-dd\"}").build();
        }
    }

    // POST create new reservation
    @POST
    public Response createReservation(Reservation reservation) {
        // Check for conflicts
        if (reservationDAO.hasConflict(reservation)) {
            return Response.status(Response.Status.CONFLICT)
                           .entity("{\"error\": \"Conflit de réservation. La salle est déjà réservée pour ce créneau.\"}").build();
        }
        
        reservation.setStatut("CONFIRMEE");
        if (reservationDAO.creer(reservation)) {
            return Response.status(Response.Status.CREATED).entity(reservation).build();
        }
        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Échec de création de la réservation\"}").build();
    }

    // PUT update reservation
    @PUT
    @Path("/{id}")
    public Response updateReservation(@PathParam("id") int id, Reservation reservation) {
        reservation.setId(id);
        if (reservationDAO.mettreAJour(reservation)) {
            return Response.ok(reservation).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Réservation non trouvée\"}").build();
    }

    // PUT cancel reservation
    @PUT
    @Path("/{id}/annuler")
    public Response cancelReservation(@PathParam("id") int id) {
        if (reservationDAO.annuler(id)) {
            return Response.ok("{\"message\": \"Réservation annulée avec succès\"}").build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Réservation non trouvée\"}").build();
    }

    // DELETE reservation
    @DELETE
    @Path("/{id}")
    public Response deleteReservation(@PathParam("id") int id) {
        if (reservationDAO.supprimer(id)) {
            return Response.ok("{\"message\": \"Réservation supprimée avec succès\"}").build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Réservation non trouvée\"}").build();
    }
}
