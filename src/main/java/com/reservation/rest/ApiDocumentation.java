package com.reservation.rest;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.lang.management.ManagementFactory;
import java.util.*;

/**
 * REST API Documentation Endpoint
 * Provides information about all available REST endpoints
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class ApiDocumentation {

    @GET
    public Response getApiInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "RéservaSalle API");
        info.put("version", "1.0.0");
        info.put("description", "API REST pour le système de réservation de salles de réunion");
        info.put("baseUrl", "http://localhost:8080/api");
        
        // Endpoints
        List<Map<String, String>> endpoints = new ArrayList<>();
        
        // Salles endpoints
        endpoints.add(createEndpoint("GET", "/salles", "Récupérer toutes les salles"));
        endpoints.add(createEndpoint("GET", "/salles/{id}", "Récupérer une salle par ID"));
        endpoints.add(createEndpoint("GET", "/salles/disponibles", "Récupérer les salles disponibles"));
        endpoints.add(createEndpoint("POST", "/salles", "Créer une nouvelle salle (admin)"));
        endpoints.add(createEndpoint("PUT", "/salles/{id}", "Modifier une salle (admin)"));
        endpoints.add(createEndpoint("DELETE", "/salles/{id}", "Supprimer une salle (admin)"));
        
        // Reservations endpoints
        endpoints.add(createEndpoint("GET", "/reservations", "Récupérer toutes les réservations"));
        endpoints.add(createEndpoint("GET", "/reservations/{id}", "Récupérer une réservation par ID"));
        endpoints.add(createEndpoint("GET", "/reservations/utilisateur/{id}", "Réservations par utilisateur"));
        endpoints.add(createEndpoint("GET", "/reservations/salle/{id}", "Réservations par salle"));
        endpoints.add(createEndpoint("GET", "/reservations/date/{date}", "Réservations par date (yyyy-MM-dd)"));
        endpoints.add(createEndpoint("GET", "/reservations/disponibilite/{salleId}/{date}", "Vérifier disponibilité"));
        endpoints.add(createEndpoint("POST", "/reservations", "Créer une réservation"));
        endpoints.add(createEndpoint("PUT", "/reservations/{id}", "Modifier une réservation"));
        endpoints.add(createEndpoint("DELETE", "/reservations/{id}", "Annuler une réservation"));
        
        // Users endpoints
        endpoints.add(createEndpoint("GET", "/utilisateurs", "Récupérer tous les utilisateurs (admin)"));
        endpoints.add(createEndpoint("GET", "/utilisateurs/{id}", "Récupérer un utilisateur par ID"));
        endpoints.add(createEndpoint("POST", "/utilisateurs", "Créer un utilisateur"));
        endpoints.add(createEndpoint("POST", "/utilisateurs/login", "Authentification"));
        
        info.put("endpoints", endpoints);
        
        // Other services
        Map<String, String> otherServices = new LinkedHashMap<>();
        otherServices.put("SOAP", "http://localhost:8081/reservation?wsdl");
        otherServices.put("RMI", "rmi://localhost:1099/ReservationService");
        otherServices.put("Socket", "tcp://localhost:9999");
        info.put("otherServices", otherServices);
        
        return Response.ok(info).build();
    }
    
    @GET
    @Path("/health")
    public Response healthCheck() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("service", "REST API");
        health.put("port", 8080);
        return Response.ok(health).build();
    }
    
    @GET
    @Path("/stats")
    public Response getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("uptime", ManagementFactory.getRuntimeMXBean().getUptime());
        stats.put("memoryUsed", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        stats.put("memoryTotal", Runtime.getRuntime().totalMemory());
        stats.put("processors", Runtime.getRuntime().availableProcessors());
        stats.put("javaVersion", System.getProperty("java.version"));
        return Response.ok(stats).build();
    }
    
    private Map<String, String> createEndpoint(String method, String path, String description) {
        Map<String, String> endpoint = new LinkedHashMap<>();
        endpoint.put("method", method);
        endpoint.put("path", path);
        endpoint.put("description", description);
        return endpoint;
    }
}
