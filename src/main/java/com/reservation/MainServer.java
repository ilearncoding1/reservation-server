package com.reservation;

import com.reservation.rest.RestServer;
import com.reservation.rmi.RMIServer;
import com.reservation.soap.SoapServer;
import com.reservation.socket.SocketServer;

/**
 * Main launcher to start all servers
 */
public class MainServer {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     SYSTÈME DE RÉSERVATION DE SALLES DE RÉUNION              ║");
        System.out.println("║                    Distributed System                         ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();

        // Start REST Server in a separate thread
        new Thread(() -> {
            try {
                System.out.println("[1/4] Starting REST Server...");
                RestServer.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Failed to start REST Server: " + e.getMessage());
            }
        }, "REST-Server").start();

        // Give REST server time to start
        sleep(2000);

        // Start SOAP Server in a separate thread
        new Thread(() -> {
            try {
                System.out.println("[2/4] Starting SOAP Server...");
                SoapServer.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Failed to start SOAP Server: " + e.getMessage());
            }
        }, "SOAP-Server").start();

        // Give SOAP server time to start
        sleep(2000);

        // Start RMI Server in a separate thread
        new Thread(() -> {
            try {
                System.out.println("[3/4] Starting RMI Server...");
                RMIServer.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Failed to start RMI Server: " + e.getMessage());
            }
        }, "RMI-Server").start();

        // Give RMI server time to start
        sleep(2000);

        // Start Socket Server in a separate thread
        new Thread(() -> {
            try {
                System.out.println("[4/4] Starting Socket Server...");
                SocketServer.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Failed to start Socket Server: " + e.getMessage());
            }
        }, "Socket-Server").start();

        sleep(2000);

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   ALL SERVERS STARTED                        ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║  REST API:      http://localhost:8080/api/                   ║");
        System.out.println("║  SOAP WSDL:     http://localhost:8081/reservation?wsdl       ║");
        System.out.println("║  RMI Registry:  localhost:1099 (ReservationService)          ║");
        System.out.println("║  Socket Server: localhost:9999                               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
