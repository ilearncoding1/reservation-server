package com.reservation.socket;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * TCP Socket Server for real-time notifications
 * Handles real-time updates on room availability and reservation confirmations
 */
public class SocketServer {

    private static final int PORT = 9999;
    private static ServerSocket serverSocket;
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static volatile boolean running = true;

    public static void main(String[] args) {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("==============================================");
            System.out.println("Socket Server started on port " + PORT);
            System.out.println("==============================================");
            System.out.println("Commands available:");
            System.out.println("  - SUBSCRIBE:<salleId> - Subscribe to room updates");
            System.out.println("  - UNSUBSCRIBE:<salleId> - Unsubscribe from room updates");
            System.out.println("  - NOTIFY:<salleId>:<message> - Send notification (admin)");
            System.out.println("  - LIST_CLIENTS - List connected clients");
            System.out.println("  - BROADCAST:<message> - Broadcast to all clients");
            System.out.println("==============================================");
            System.out.println("Waiting for client connections...");

            // Start console input thread for admin commands
            new Thread(() -> handleAdminCommands()).start();

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(clientSocket);
                    clients.add(handler);
                    new Thread(handler).start();
                    System.out.println("[+] New client connected: " + clientSocket.getInetAddress());
                } catch (SocketException e) {
                    if (running) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Broadcast message to all connected clients
    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage("[BROADCAST] " + message);
        }
    }

    // Notify clients subscribed to a specific room
    public static void notifyRoom(int salleId, String message) {
        for (ClientHandler client : clients) {
            if (client.isSubscribedTo(salleId)) {
                client.sendMessage("[ROOM " + salleId + "] " + message);
            }
        }
    }

    // Remove a client from the list
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    // Admin commands handler
    private static void handleAdminCommands() {
        BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));
        try {
            while (running) {
                String command = consoleReader.readLine();
                if (command == null) continue;
                
                if (command.startsWith("BROADCAST:")) {
                    String msg = command.substring(10);
                    broadcast(msg);
                    System.out.println("[Admin] Broadcast sent: " + msg);
                } else if (command.startsWith("NOTIFY:")) {
                    String[] parts = command.substring(7).split(":", 2);
                    if (parts.length == 2) {
                        int salleId = Integer.parseInt(parts[0]);
                        notifyRoom(salleId, parts[1]);
                        System.out.println("[Admin] Notification sent to room " + salleId);
                    }
                } else if (command.equals("LIST_CLIENTS")) {
                    System.out.println("Connected clients: " + clients.size());
                    for (ClientHandler c : clients) {
                        System.out.println("  - " + c.getClientInfo());
                    }
                } else if (command.equals("STOP")) {
                    running = false;
                    serverSocket.close();
                    System.out.println("Server stopped.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Inner class to handle each client
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private Set<Integer> subscribedRooms = new HashSet<>();
        private String clientName = "Anonymous";

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            try {
                sendMessage("Bienvenue sur le serveur de notifications de réservation!");
                sendMessage("Commandes: SUBSCRIBE:<salleId>, UNSUBSCRIBE:<salleId>, NAME:<votrenom>, QUIT");
                
                String message;
                while ((message = in.readLine()) != null) {
                    handleMessage(message);
                }
            } catch (IOException e) {
                System.out.println("[-] Client disconnected: " + getClientInfo());
            } finally {
                cleanup();
            }
        }

        private void handleMessage(String message) {
            System.out.println("[" + clientName + "] " + message);
            
            if (message.startsWith("SUBSCRIBE:")) {
                try {
                    int salleId = Integer.parseInt(message.substring(10));
                    subscribedRooms.add(salleId);
                    sendMessage("✅ Abonné aux notifications de la salle " + salleId);
                } catch (NumberFormatException e) {
                    sendMessage("❌ ID de salle invalide");
                }
            } else if (message.startsWith("UNSUBSCRIBE:")) {
                try {
                    int salleId = Integer.parseInt(message.substring(12));
                    subscribedRooms.remove(salleId);
                    sendMessage("✅ Désabonné des notifications de la salle " + salleId);
                } catch (NumberFormatException e) {
                    sendMessage("❌ ID de salle invalide");
                }
            } else if (message.startsWith("NAME:")) {
                clientName = message.substring(5);
                sendMessage("✅ Nom défini: " + clientName);
            } else if (message.equals("LIST")) {
                sendMessage("Abonnements: " + subscribedRooms.toString());
            } else if (message.equals("PING")) {
                sendMessage("PONG");
            } else if (message.equals("LIST_ROOMS")) {
                sendMessage("Salles disponibles: Utilisez SUBSCRIBE:<id> pour vous abonner");
            } else if (message.startsWith("NOTIFY:")) {
                // Handle notification from NotificationHelper
                String[] parts = message.substring(7).split(":", 2);
                if (parts.length == 2) {
                    try {
                        int salleId = Integer.parseInt(parts[0]);
                        notifyRoom(salleId, parts[1]);
                        System.out.println("[Server] Notification sent to room " + salleId);
                    } catch (NumberFormatException e) {
                        System.err.println("[Server] Invalid room ID in notification");
                    }
                }
            } else if (message.startsWith("ADMIN_BROADCAST:")) {
                String broadcastMsg = message.substring(16);
                broadcast(broadcastMsg);
                System.out.println("[Server] Broadcast sent: " + broadcastMsg);
            } else if (message.equals("QUIT")) {
                sendMessage("Au revoir!");
                cleanup();
            } else {
                sendMessage("Commande non reconnue: " + message);
            }
        }

        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        public boolean isSubscribedTo(int salleId) {
            return subscribedRooms.contains(salleId);
        }

        public String getClientInfo() {
            return clientName + " @ " + socket.getInetAddress() + " (Rooms: " + subscribedRooms + ")";
        }

        private void cleanup() {
            try {
                removeClient(this);
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
