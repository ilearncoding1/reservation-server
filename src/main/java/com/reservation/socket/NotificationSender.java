package com.reservation.socket;

import java.io.*;
import java.net.*;

/**
 * Notification Sender utility to send notifications to the Socket Server
 * This can be used by other services (REST, SOAP, RMI) to trigger notifications
 */
public class NotificationSender {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;

    /**
     * Send a notification for a specific room (async)
     */
    public static void notifyRoom(int salleId, String message) {
        sendAsync("NOTIFY:" + salleId + ":" + message);
    }

    /**
     * Broadcast a message to all connected clients (async)
     */
    public static void broadcast(String message) {
        sendAsync("ADMIN_BROADCAST:" + message);
    }

    /**
     * Notify about a new reservation
     */
    public static void notifyNewReservation(int salleId, String salleName, String date, String heureDebut, String heureFin) {
        String message = "🆕 Nouvelle réservation: " + salleName + " le " + date + " de " + heureDebut + " à " + heureFin;
        notifyRoom(salleId, message);
    }

    /**
     * Notify about a cancelled reservation
     */
    public static void notifyCancelledReservation(int salleId, String salleName, String date, String heureDebut, String heureFin) {
        String message = "❌ Réservation annulée: " + salleName + " le " + date + " de " + heureDebut + " à " + heureFin + " - Créneau disponible!";
        notifyRoom(salleId, message);
    }
    
    /**
     * Notify about room availability change
     */
    public static void notifyRoomAvailabilityChange(int salleId, String salleName, boolean available) {
        String status = available ? "✅ disponible" : "🔒 indisponible";
        String message = "Salle " + salleName + " est maintenant " + status;
        notifyRoom(salleId, message);
    }
    
    /**
     * Check if the notification server is available
     */
    public static boolean isServerAvailable() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(SERVER_HOST, SERVER_PORT), 1000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Send message asynchronously to avoid blocking
     */
    private static void sendAsync(String message) {
        new Thread(() -> {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(SERVER_HOST, SERVER_PORT), 2000);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println(message);
                Thread.sleep(100); // Ensure message is sent
            } catch (Exception e) {
                // Server might not be running - fail silently
                System.err.println("[NotificationSender] Could not send: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * Send message synchronously (blocking)
     */
    private static void sendSync(String message) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(message);
        } catch (IOException e) {
            System.err.println("[NotificationSender] Could not send: " + e.getMessage());
        }
    }
}
