package com.reservation.rmi;

import com.reservation.model.Reservation;
import com.reservation.model.Salle;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * RMI Client for testing the Reservation RMI service
 */
public class RMIClient {

    public static void main(String[] args) {
        try {
            // Connect to RMI registry
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            
            // Lookup the remote service
            ReservationRMI service = (ReservationRMI) registry.lookup("ReservationService");
            
            System.out.println("Connected to RMI Reservation Service");
            System.out.println("=====================================");
            
            Scanner scanner = new Scanner(System.in);
            boolean running = true;
            
            while (running) {
                System.out.println("\n--- Menu RMI Client ---");
                System.out.println("1. Consulter toutes les salles");
                System.out.println("2. Consulter les salles disponibles");
                System.out.println("3. Créer une réservation");
                System.out.println("4. Consulter mes réservations");
                System.out.println("5. Annuler une réservation");
                System.out.println("6. Vérifier disponibilité d'une salle");
                System.out.println("0. Quitter");
                System.out.print("Choix: ");
                
                int choix = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choix) {
                    case 1:
                        List<Salle> salles = service.consulterToutesSalles();
                        System.out.println("\n--- Liste des salles ---");
                        for (Salle s : salles) {
                            System.out.println(s);
                        }
                        break;
                        
                    case 2:
                        List<Salle> sallesDisponibles = service.consulterSallesDisponibles();
                        System.out.println("\n--- Salles disponibles ---");
                        for (Salle s : sallesDisponibles) {
                            System.out.println(s);
                        }
                        break;
                        
                    case 3:
                        System.out.print("ID de la salle: ");
                        int salleId = scanner.nextInt();
                        System.out.print("Votre ID utilisateur: ");
                        int userId = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Date (yyyy-MM-dd): ");
                        String date = scanner.nextLine();
                        System.out.print("Heure début (HH:mm): ");
                        String debut = scanner.nextLine();
                        System.out.print("Heure fin (HH:mm): ");
                        String fin = scanner.nextLine();
                        System.out.print("Description: ");
                        String desc = scanner.nextLine();
                        
                        Reservation newRes = service.creerReservation(salleId, userId, date, debut, fin, desc);
                        if (newRes != null) {
                            System.out.println("✅ Réservation créée avec succès: " + newRes);
                        } else {
                            System.out.println("❌ Échec de la réservation (conflit horaire probable)");
                        }
                        break;
                        
                    case 4:
                        System.out.print("Votre ID utilisateur: ");
                        int uid = scanner.nextInt();
                        List<Reservation> mesRes = service.consulterReservationsUtilisateur(uid);
                        System.out.println("\n--- Vos réservations ---");
                        for (Reservation r : mesRes) {
                            System.out.println(r);
                        }
                        break;
                        
                    case 5:
                        System.out.print("ID de la réservation à annuler: ");
                        int resId = scanner.nextInt();
                        boolean annule = service.annulerReservation(resId);
                        System.out.println(annule ? "✅ Réservation annulée" : "❌ Échec de l'annulation");
                        break;
                        
                    case 6:
                        System.out.print("ID de la salle: ");
                        int sid = scanner.nextInt();
                        scanner.nextLine();
                        System.out.print("Date (yyyy-MM-dd): ");
                        String dateCheck = scanner.nextLine();
                        System.out.print("Heure début (HH:mm): ");
                        String debutCheck = scanner.nextLine();
                        System.out.print("Heure fin (HH:mm): ");
                        String finCheck = scanner.nextLine();
                        
                        boolean dispo = service.verifierDisponibilite(sid, dateCheck, debutCheck, finCheck);
                        System.out.println(dispo ? "✅ Créneau disponible" : "❌ Créneau non disponible");
                        break;
                        
                    case 0:
                        running = false;
                        System.out.println("Au revoir!");
                        break;
                        
                    default:
                        System.out.println("Choix invalide");
                }
            }
            
            scanner.close();
            
        } catch (Exception e) {
            System.err.println("RMI Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
