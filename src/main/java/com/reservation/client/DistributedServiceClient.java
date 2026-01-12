package com.reservation.client;

import com.reservation.model.Reservation;
import com.reservation.model.Salle;
import com.reservation.rmi.ReservationRMI;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.*;
import java.net.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

/**
 * Client for testing all distributed services
 * REST, SOAP, RMI, and Socket
 */
public class DistributedServiceClient {
    
    // Service endpoints
    private static final String REST_BASE_URL = "http://localhost:8080/api";
    private static final String SOAP_WSDL_URL = "http://localhost:8081/reservation?wsdl";
    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;
    private static final String SOCKET_HOST = "localhost";
    private static final int SOCKET_PORT = 9999;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    // ==================== REST CLIENT ====================
    
    /**
     * Get all rooms via REST API
     */
    public List<Salle> restGetAllRooms() throws Exception {
        String response = httpGet(REST_BASE_URL + "/salles");
        CollectionType listType = objectMapper.getTypeFactory()
            .constructCollectionType(List.class, Salle.class);
        return objectMapper.readValue(response, listType);
    }
    
    /**
     * Get all reservations via REST API
     */
    public List<Reservation> restGetAllReservations() throws Exception {
        String response = httpGet(REST_BASE_URL + "/reservations");
        CollectionType listType = objectMapper.getTypeFactory()
            .constructCollectionType(List.class, Reservation.class);
        return objectMapper.readValue(response, listType);
    }
    
    /**
     * Get reservations by room via REST API
     */
    public List<Reservation> restGetReservationsByRoom(int salleId) throws Exception {
        String response = httpGet(REST_BASE_URL + "/reservations/salle/" + salleId);
        CollectionType listType = objectMapper.getTypeFactory()
            .constructCollectionType(List.class, Reservation.class);
        return objectMapper.readValue(response, listType);
    }
    
    /**
     * Create a reservation via REST API
     */
    public boolean restCreateReservation(Reservation reservation) throws Exception {
        String json = objectMapper.writeValueAsString(reservation);
        int responseCode = httpPost(REST_BASE_URL + "/reservations", json);
        return responseCode == 201;
    }
    
    // ==================== RMI CLIENT ====================
    
    /**
     * Get RMI service proxy
     */
    public ReservationRMI getRMIService() throws Exception {
        Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
        return (ReservationRMI) registry.lookup("ReservationService");
    }
    
    /**
     * Get all rooms via RMI
     */
    public List<Salle> rmiGetAllRooms() throws Exception {
        return getRMIService().consulterToutesSalles();
    }
    
    /**
     * Get all reservations via RMI
     */
    public List<Reservation> rmiGetAllReservations() throws Exception {
        return getRMIService().consulterToutesReservations();
    }
    
    /**
     * Create a reservation via RMI
     */
    public Reservation rmiCreateReservation(int salleId, int utilisateurId, String date,
            String heureDebut, String heureFin, String description) throws Exception {
        return getRMIService().creerReservation(salleId, utilisateurId, date, heureDebut, heureFin, description);
    }
    
    /**
     * Check availability via RMI
     */
    public boolean rmiCheckAvailability(int salleId, String date, String heureDebut, String heureFin) throws Exception {
        return getRMIService().verifierDisponibilite(salleId, date, heureDebut, heureFin);
    }
    
    // ==================== SOCKET CLIENT ====================
    
    /**
     * Connect to socket server and subscribe to a room
     */
    public Socket connectToSocketServer() throws Exception {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(SOCKET_HOST, SOCKET_PORT), 5000);
        return socket;
    }
    
    /**
     * Send a command to socket server
     */
    public String sendSocketCommand(Socket socket, String command) throws Exception {
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        
        out.println(command);
        socket.setSoTimeout(2000);
        
        try {
            return in.readLine();
        } catch (SocketTimeoutException e) {
            return null;
        }
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Check if REST server is available
     */
    public boolean isRestAvailable() {
        try {
            httpGet(REST_BASE_URL + "/salles");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if SOAP server is available
     */
    public boolean isSoapAvailable() {
        try {
            httpGet(SOAP_WSDL_URL);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if RMI server is available
     */
    public boolean isRmiAvailable() {
        try {
            getRMIService();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if Socket server is available
     */
    public boolean isSocketAvailable() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(SOCKET_HOST, SOCKET_PORT), 2000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // ==================== HTTP HELPERS ====================
    
    private String httpGet(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("HTTP GET failed with code: " + responseCode);
        }
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        conn.disconnect();
        
        return response.toString();
    }
    
    private int httpPost(String urlString, String json) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = json.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        conn.disconnect();
        
        return responseCode;
    }
    
    // ==================== MAIN TEST ====================
    
    public static void main(String[] args) {
        DistributedServiceClient client = new DistributedServiceClient();
        
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           DISTRIBUTED SERVICES TEST CLIENT                    ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        // Test REST
        System.out.println("Testing REST API...");
        System.out.println("  Available: " + client.isRestAvailable());
        
        // Test SOAP
        System.out.println("\nTesting SOAP Service...");
        System.out.println("  Available: " + client.isSoapAvailable());
        
        // Test RMI
        System.out.println("\nTesting RMI Service...");
        System.out.println("  Available: " + client.isRmiAvailable());
        
        // Test Socket
        System.out.println("\nTesting Socket Server...");
        System.out.println("  Available: " + client.isSocketAvailable());
        
        System.out.println("\n══════════════════════════════════════════════════════════════");
        
        // If REST is available, do some more tests
        if (client.isRestAvailable()) {
            try {
                System.out.println("\nREST API Details:");
                List<Salle> rooms = client.restGetAllRooms();
                System.out.println("  Rooms found: " + rooms.size());
                
                List<Reservation> reservations = client.restGetAllReservations();
                System.out.println("  Reservations found: " + reservations.size());
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
        
        // If RMI is available, do some more tests
        if (client.isRmiAvailable()) {
            try {
                System.out.println("\nRMI Service Details:");
                List<Salle> rooms = client.rmiGetAllRooms();
                System.out.println("  Rooms found: " + rooms.size());
                
                List<Reservation> reservations = client.rmiGetAllReservations();
                System.out.println("  Reservations found: " + reservations.size());
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }
}
