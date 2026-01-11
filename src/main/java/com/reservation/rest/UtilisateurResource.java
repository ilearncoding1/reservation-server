package com.reservation.rest;

import com.reservation.dao.UtilisateurDAO;
import com.reservation.model.Utilisateur;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * REST API for Utilisateur (User) operations
 */
@Path("/utilisateurs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UtilisateurResource {

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    // GET all users
    @GET
    public Response getAllUtilisateurs() {
        List<Utilisateur> utilisateurs = utilisateurDAO.trouverTous();
        // Remove passwords from response
        utilisateurs.forEach(u -> u.setMotDePasse(null));
        return Response.ok(utilisateurs).build();
    }

    // GET user by ID
    @GET
    @Path("/{id}")
    public Response getUtilisateurById(@PathParam("id") int id) {
        Utilisateur utilisateur = utilisateurDAO.trouverParId(id);
        if (utilisateur != null) {
            utilisateur.setMotDePasse(null); // Don't expose password
            return Response.ok(utilisateur).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Utilisateur non trouvé\"}").build();
    }

    // POST register new user
    @POST
    @Path("/inscription")
    public Response registerUtilisateur(Utilisateur utilisateur) {
        // Check if email already exists
        if (utilisateurDAO.trouverParEmail(utilisateur.getEmail()) != null) {
            return Response.status(Response.Status.CONFLICT)
                           .entity("{\"error\": \"Email déjà utilisé\"}").build();
        }
        
        utilisateur.setRole("USER"); // Default role
        if (utilisateurDAO.creer(utilisateur)) {
            utilisateur.setMotDePasse(null);
            return Response.status(Response.Status.CREATED).entity(utilisateur).build();
        }
        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Échec de l'inscription\"}").build();
    }

    // POST authenticate user
    @POST
    @Path("/connexion")
    public Response authenticateUtilisateur(Utilisateur credentials) {
        Utilisateur utilisateur = utilisateurDAO.authentifier(credentials.getEmail(), credentials.getMotDePasse());
        if (utilisateur != null) {
            utilisateur.setMotDePasse(null);
            return Response.ok(utilisateur).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED)
                       .entity("{\"error\": \"Email ou mot de passe incorrect\"}").build();
    }

    // PUT update user
    @PUT
    @Path("/{id}")
    public Response updateUtilisateur(@PathParam("id") int id, Utilisateur utilisateur) {
        utilisateur.setId(id);
        if (utilisateurDAO.mettreAJour(utilisateur)) {
            utilisateur.setMotDePasse(null);
            return Response.ok(utilisateur).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Utilisateur non trouvé\"}").build();
    }

    // DELETE user
    @DELETE
    @Path("/{id}")
    public Response deleteUtilisateur(@PathParam("id") int id) {
        if (utilisateurDAO.supprimer(id)) {
            return Response.ok("{\"message\": \"Utilisateur supprimé avec succès\"}").build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"Utilisateur non trouvé\"}").build();
    }
}
