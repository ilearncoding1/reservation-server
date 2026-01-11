package com.reservation.rest;

import com.reservation.dao.SalleDAO;
import com.reservation.model.Salle;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * REST API for Salle (Meeting Room) operations
 */
@Path("/salles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SalleResource {

    private SalleDAO salleDAO = new SalleDAO();

    // GET all rooms
    @GET
    public Response getAllSalles() {
        List<Salle> salles = salleDAO.trouverToutes();
        return Response.ok(salles).build();
    }

    // GET room by ID
    @GET
    @Path("/{id}")
    public Response getSalleById(@PathParam("id") int id) {
        Salle salle = salleDAO.trouverParId(id);
        if (salle != null) {
            return Response.ok(salle).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Salle non trouvée\"}").build();
    }

    // GET rooms by type
    @GET
    @Path("/type/{type}")
    public Response getSallesByType(@PathParam("type") String type) {
        List<Salle> salles = salleDAO.trouverParType(type);
        return Response.ok(salles).build();
    }

    // GET available rooms
    @GET
    @Path("/disponibles")
    public Response getAvailableSalles() {
        List<Salle> salles = salleDAO.trouverDisponibles();
        return Response.ok(salles).build();
    }

    // POST create new room
    @POST
    public Response createSalle(Salle salle) {
        if (salleDAO.creer(salle)) {
            return Response.status(Response.Status.CREATED).entity(salle).build();
        }
        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Échec de création de la salle\"}").build();
    }

    // PUT update room
    @PUT
    @Path("/{id}")
    public Response updateSalle(@PathParam("id") int id, Salle salle) {
        salle.setId(id);
        if (salleDAO.mettreAJour(salle)) {
            return Response.ok(salle).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Salle non trouvée\"}").build();
    }

    // DELETE room
    @DELETE
    @Path("/{id}")
    public Response deleteSalle(@PathParam("id") int id) {
        if (salleDAO.supprimer(id)) {
            return Response.ok("{\"message\": \"Salle supprimée avec succès\"}").build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Salle non trouvée\"}").build();
    }
}
