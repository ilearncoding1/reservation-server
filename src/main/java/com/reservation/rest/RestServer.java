package com.reservation.rest;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

/**
 * REST Server using Grizzly HTTP Server and Jersey
 */
public class RestServer {

    public static final String BASE_URI = "http://localhost:8080/api/";

    public static HttpServer startServer() {
        // Create a resource config that scans for JAX-RS resources and providers
        final ResourceConfig rc = new ResourceConfig()
                .packages("com.reservation.rest")
                .register(JacksonFeature.class)
                .register(CorsFilter.class);

        // Create and start a new instance of grizzly http server
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) {
        final HttpServer server = startServer();
        System.out.println("==============================================");
        System.out.println("REST Server started at " + BASE_URI);
        System.out.println("==============================================");
        System.out.println("Available endpoints:");
        System.out.println("  - GET/POST   " + BASE_URI + "salles");
        System.out.println("  - GET/PUT/DELETE " + BASE_URI + "salles/{id}");
        System.out.println("  - GET        " + BASE_URI + "salles/disponibles");
        System.out.println("  - GET/POST   " + BASE_URI + "reservations");
        System.out.println("  - GET/PUT/DELETE " + BASE_URI + "reservations/{id}");
        System.out.println("  - PUT        " + BASE_URI + "reservations/{id}/annuler");
        System.out.println("  - POST       " + BASE_URI + "utilisateurs/inscription");
        System.out.println("  - POST       " + BASE_URI + "utilisateurs/connexion");
        System.out.println("==============================================");
        System.out.println("Press Enter to stop the server...");
        
        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }
        server.shutdownNow();
    }
}
