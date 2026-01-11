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
     * Send a notification for a specific room
     */
    public static void notifyRoom(int salleId, String message) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            
            out.println("ADMIN_NOTIFY:" + salleId + ":" + message);
            
        } catch (IOException e) {
            System.err.println("Could not send notification: " + e.getMessage());
        }
    }

    /**
     * Broadcast a message to all connected clients
     */
    public static void broadcast(String message) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            
            out.println("ADMIN_BROADCAST:" + message);
            
        } catch (IOException e) {
            System.err.println("Could not broadcast: " + e.getMessage());
        }
    }

    /**
     * Notify about a new reservation
     */
    public static void notifyNewReservation(int salleId, String date, String heureDebut, String heureFin) {
        String message = "Nouvelle réservation: " + date + " de " + heureDebut + " à " + heureFin;
        notifyRoom(salleId, message);
    }

    /**
     * Notify about a cancelled reservation
     */
    public static void notifyCancelledReservation(int salleId, String date, String heureDebut, String heureFin) {
        String message = "Réservation annulée: " + date + " de " + heureDebut + " à " + heureFin + " - Créneau disponible!";
        notifyRoom(salleId, message);
    }
}
