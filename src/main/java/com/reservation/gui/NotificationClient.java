package com.reservation.gui;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Socket Notification Client for real-time updates
 * Connects to the Socket Server for live notifications
 */
public class NotificationClient {
    
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean connected = false;
    private volatile boolean running = false;
    
    private Consumer<String> notificationHandler;
    private Consumer<Boolean> connectionStatusHandler;
    private ExecutorService executor;
    
    // Notification panel components
    private JPanel notificationPanel;
    private DefaultListModel<NotificationItem> notificationListModel;
    private JList<NotificationItem> notificationList;
    private JLabel connectionStatus;
    
    public NotificationClient() {
        executor = Executors.newSingleThreadExecutor();
    }
    
    /**
     * Set handler for incoming notifications
     */
    public void setNotificationHandler(Consumer<String> handler) {
        this.notificationHandler = handler;
    }
    
    /**
     * Set handler for connection status changes
     */
    public void setConnectionStatusHandler(Consumer<Boolean> handler) {
        this.connectionStatusHandler = handler;
    }
    
    /**
     * Connect to the Socket Server
     */
    public boolean connect() {
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(SERVER_HOST, SERVER_PORT), 5000);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            connected = true;
            running = true;
            
            // Start listening thread
            executor.submit(this::listenForNotifications);
            
            if (connectionStatusHandler != null) {
                connectionStatusHandler.accept(true);
            }
            
            System.out.println("[NotificationClient] Connected to " + SERVER_HOST + ":" + SERVER_PORT);
            return true;
            
        } catch (Exception e) {
            System.err.println("[NotificationClient] Connection failed: " + e.getMessage());
            connected = false;
            
            if (connectionStatusHandler != null) {
                connectionStatusHandler.accept(false);
            }
            return false;
        }
    }
    
    /**
     * Disconnect from the server
     */
    public void disconnect() {
        running = false;
        connected = false;
        
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception e) {
            // Ignore
        }
        
        if (connectionStatusHandler != null) {
            connectionStatusHandler.accept(false);
        }
    }
    
    /**
     * Subscribe to room notifications
     */
    public void subscribeToRoom(int salleId) {
        if (connected && out != null) {
            out.println("SUBSCRIBE:" + salleId);
            System.out.println("[NotificationClient] Subscribed to room " + salleId);
        }
    }
    
    /**
     * Unsubscribe from room notifications
     */
    public void unsubscribeFromRoom(int salleId) {
        if (connected && out != null) {
            out.println("UNSUBSCRIBE:" + salleId);
            System.out.println("[NotificationClient] Unsubscribed from room " + salleId);
        }
    }
    
    /**
     * Send a ping to server
     */
    public void ping() {
        if (connected && out != null) {
            out.println("PING");
        }
    }
    
    /**
     * Listen for incoming notifications
     */
    private void listenForNotifications() {
        try {
            String message;
            while (running && (message = in.readLine()) != null) {
                final String notification = message;
                System.out.println("[NotificationClient] Received: " + notification);
                
                if (notificationHandler != null) {
                    SwingUtilities.invokeLater(() -> notificationHandler.accept(notification));
                }
                
                // Add to notification list if panel exists
                if (notificationListModel != null) {
                    SwingUtilities.invokeLater(() -> {
                        notificationListModel.add(0, new NotificationItem(notification));
                        // Keep only last 50 notifications
                        while (notificationListModel.size() > 50) {
                            notificationListModel.remove(notificationListModel.size() - 1);
                        }
                    });
                }
            }
        } catch (Exception e) {
            if (running) {
                System.err.println("[NotificationClient] Connection lost: " + e.getMessage());
                connected = false;
                
                if (connectionStatusHandler != null) {
                    SwingUtilities.invokeLater(() -> connectionStatusHandler.accept(false));
                }
            }
        }
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return connected;
    }
    
    /**
     * Create a notification panel for the GUI
     */
    public JPanel createNotificationPanel() {
        notificationPanel = new JPanel(new BorderLayout(0, 10));
        notificationPanel.setBackground(Color.WHITE);
        notificationPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Header with connection status
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("🔔 Notifications en temps réel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(new Color(52, 73, 94));
        
        connectionStatus = new JLabel("● Déconnecté");
        connectionStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        connectionStatus.setForeground(new Color(231, 76, 60));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(connectionStatus, BorderLayout.EAST);
        
        // Notification list
        notificationListModel = new DefaultListModel<>();
        notificationList = new JList<>(notificationListModel);
        notificationList.setCellRenderer(new NotificationCellRenderer());
        notificationList.setFixedCellHeight(50);
        
        JScrollPane scrollPane = new JScrollPane(notificationList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.setPreferredSize(new Dimension(300, 200));
        
        // Control buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buttonPanel.setOpaque(false);
        
        JButton connectBtn = createSmallButton("Connecter", new Color(39, 174, 96));
        connectBtn.addActionListener(e -> {
            if (!connected) {
                if (connect()) {
                    connectBtn.setText("Déconnecter");
                    connectBtn.setBackground(new Color(231, 76, 60));
                }
            } else {
                disconnect();
                connectBtn.setText("Connecter");
                connectBtn.setBackground(new Color(39, 174, 96));
            }
        });
        
        JButton clearBtn = createSmallButton("Effacer", new Color(52, 73, 94));
        clearBtn.addActionListener(e -> notificationListModel.clear());
        
        buttonPanel.add(connectBtn);
        buttonPanel.add(clearBtn);
        
        // Set connection status handler
        setConnectionStatusHandler(isConnected -> {
            if (isConnected) {
                connectionStatus.setText("● Connecté");
                connectionStatus.setForeground(new Color(39, 174, 96));
                connectBtn.setText("Déconnecter");
                connectBtn.setBackground(new Color(231, 76, 60));
            } else {
                connectionStatus.setText("● Déconnecté");
                connectionStatus.setForeground(new Color(231, 76, 60));
                connectBtn.setText("Connecter");
                connectBtn.setBackground(new Color(39, 174, 96));
            }
        });
        
        notificationPanel.add(headerPanel, BorderLayout.NORTH);
        notificationPanel.add(scrollPane, BorderLayout.CENTER);
        notificationPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return notificationPanel;
    }
    
    private JButton createSmallButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 10));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    /**
     * Shutdown the client
     */
    public void shutdown() {
        disconnect();
        executor.shutdown();
    }
    
    // Inner class for notification item
    public static class NotificationItem {
        private String message;
        private long timestamp;
        
        public NotificationItem(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getMessage() {
            return message;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        public String getFormattedTime() {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
            return sdf.format(new java.util.Date(timestamp));
        }
    }
    
    // Cell renderer for notifications
    private static class NotificationCellRenderer extends JPanel implements ListCellRenderer<NotificationItem> {
        private JLabel timeLabel;
        private JLabel messageLabel;
        
        public NotificationCellRenderer() {
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            
            timeLabel = new JLabel();
            timeLabel.setFont(new Font("Consolas", Font.PLAIN, 10));
            timeLabel.setForeground(new Color(127, 140, 141));
            
            messageLabel = new JLabel();
            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }
        
        @Override
        public Component getListCellRendererComponent(JList<? extends NotificationItem> list,
                NotificationItem value, int index, boolean isSelected, boolean cellHasFocus) {
            
            timeLabel.setText(value.getFormattedTime());
            messageLabel.setText("<html>" + value.getMessage() + "</html>");
            
            if (isSelected) {
                setBackground(new Color(41, 128, 185, 50));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
            }
            
            // Color based on message type
            if (value.getMessage().contains("[BROADCAST]")) {
                messageLabel.setForeground(new Color(41, 128, 185));
            } else if (value.getMessage().contains("[ROOM")) {
                messageLabel.setForeground(new Color(39, 174, 96));
            } else {
                messageLabel.setForeground(new Color(44, 62, 80));
            }
            
            removeAll();
            add(timeLabel, BorderLayout.WEST);
            add(messageLabel, BorderLayout.CENTER);
            
            return this;
        }
    }
}
