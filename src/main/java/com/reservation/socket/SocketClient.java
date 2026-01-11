package com.reservation.socket;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * TCP Socket Client for receiving real-time notifications
 */
public class SocketClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;
    private static Socket socket;
    private static PrintWriter out;
    private static BufferedReader in;
    private static volatile boolean running = true;

    public static void main(String[] args) {
        try {
            // Connect to server
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("==============================================");
            System.out.println("Connected to Notification Server");
            System.out.println("==============================================");

            // Start thread to receive messages from server
            Thread receiveThread = new Thread(() -> receiveMessages());
            receiveThread.start();

            // Main thread handles user input
            Scanner scanner = new Scanner(System.in);
            System.out.println("\nCommandes disponibles:");
            System.out.println("  - NAME:<votrenom>      : Définir votre nom");
            System.out.println("  - SUBSCRIBE:<salleId>  : S'abonner aux notifications d'une salle");
            System.out.println("  - UNSUBSCRIBE:<salleId>: Se désabonner d'une salle");
            System.out.println("  - LIST                 : Lister vos abonnements");
            System.out.println("  - QUIT                 : Quitter\n");

            while (running) {
                String userInput = scanner.nextLine();
                if (userInput.equalsIgnoreCase("QUIT")) {
                    sendMessage("QUIT");
                    running = false;
                } else {
                    sendMessage(userInput);
                }
            }

            scanner.close();
            cleanup();

        } catch (IOException e) {
            System.err.println("Impossible de se connecter au serveur: " + e.getMessage());
        }
    }

    private static void receiveMessages() {
        try {
            String message;
            while (running && (message = in.readLine()) != null) {
                System.out.println("\n📢 " + message);
                System.out.print("> ");
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Connexion perdue avec le serveur");
            }
        }
    }

    private static void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private static void cleanup() {
        try {
            running = false;
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("Déconnecté du serveur.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
