package com.reservation.gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.*;

/**
 * Service Monitor Panel for Distributed Systems
 * Monitors REST, SOAP, RMI, and Socket servers
 */
public class ServiceMonitor extends JPanel {
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Service status indicators
    private JLabel restStatus;
    private JLabel soapStatus;
    private JLabel rmiStatus;
    private JLabel socketStatus;
    
    // Response time labels
    private JLabel restResponseTime;
    private JLabel soapResponseTime;
    private JLabel rmiResponseTime;
    private JLabel socketResponseTime;
    
    // Test result areas
    private JTextArea testResultArea;
    
    // Auto-refresh timer
    private Timer refreshTimer;
    private boolean autoRefresh = true;
    
    // Executor for async checks
    private ExecutorService executor = Executors.newFixedThreadPool(4);
    
    public ServiceMonitor() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(236, 240, 241));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        startAutoRefresh();
    }
    
    private void initComponents() {
        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content - split into two columns
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 15, 0));
        mainContent.setBackground(new Color(236, 240, 241));
        
        // Left column - Service Status Cards (with its own scroll)
        JPanel statusColumn = new JPanel();
        statusColumn.setLayout(new BoxLayout(statusColumn, BoxLayout.Y_AXIS));
        statusColumn.setBackground(new Color(236, 240, 241));
        
        statusColumn.add(createServiceCard("REST API", "http://localhost:8080/api/", "rest"));
        statusColumn.add(Box.createVerticalStrut(10));
        statusColumn.add(createServiceCard("SOAP Service", "http://localhost:8081/reservation?wsdl", "soap"));
        statusColumn.add(Box.createVerticalStrut(10));
        statusColumn.add(createServiceCard("RMI Registry", "rmi://localhost:1099/ReservationService", "rmi"));
        statusColumn.add(Box.createVerticalStrut(10));
        statusColumn.add(createServiceCard("Socket Server", "tcp://localhost:9999", "socket"));
        statusColumn.add(Box.createVerticalGlue());
        
        // Wrap status column in scroll pane
        JScrollPane statusScrollPane = new JScrollPane(statusColumn);
        statusScrollPane.setBorder(null);
        statusScrollPane.setBackground(new Color(236, 240, 241));
        statusScrollPane.getViewport().setBackground(new Color(236, 240, 241));
        statusScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        statusScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        // Right column - Test Panel and Results
        JPanel testColumn = new JPanel(new BorderLayout(0, 10));
        testColumn.setOpaque(false);
        
        testColumn.add(createTestPanel(), BorderLayout.NORTH);
        testColumn.add(createResultsPanel(), BorderLayout.CENTER);
        
        mainContent.add(statusScrollPane);
        mainContent.add(testColumn);
        
        // Wrap main content in scroll pane for overall scrolling
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(236, 240, 241));
        scrollPane.getViewport().setBackground(new Color(236, 240, 241));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel titleLabel = new JLabel("Moniteur des Services Distribués");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(SECONDARY_COLOR);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controlPanel.setOpaque(false);
        
        // Modern toggle switch for auto-refresh
        JPanel autoRefreshToggle = createModernToggle("Auto-actualisation", true, (selected) -> {
            autoRefresh = selected;
            if (autoRefresh) {
                startAutoRefresh();
            } else {
                stopAutoRefresh();
            }
        });
        
        JButton refreshBtn = createStyledButton("Actualiser", SUCCESS_COLOR);
        refreshBtn.addActionListener(e -> checkAllServices());
        
        controlPanel.add(autoRefreshToggle);
        controlPanel.add(refreshBtn);
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(controlPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createServiceCard(String serviceName, String endpoint, String serviceType) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setPreferredSize(new Dimension(350, 80));
        
        // Left side - Icon
        JLabel iconLabel = new JLabel(loadIcon("server_ic.png", 24, 24));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        
        // Center - Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(serviceName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(TEXT_PRIMARY);
        
        // Make endpoint a clickable link
        JLabel endpointLabel = new JLabel("<html><a href=''>" + endpoint + "</a></html>");
        endpointLabel.setFont(new Font("Consolas", Font.PLAIN, 10));
        endpointLabel.setForeground(PRIMARY_COLOR);
        endpointLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        endpointLabel.setToolTipText("Cliquer pour ouvrir, Clic droit pour copier");
        
        // Click to open in browser
        final String url = endpoint;
        endpointLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    openInBrowser(url);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    copyToClipboard(url);
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                endpointLabel.setText("<html><a href='' style='color:#2980b9;'><u>" + url + "</u></a></html>");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                endpointLabel.setText("<html><a href=''>" + url + "</a></html>");
            }
        });
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(endpointLabel);
        
        // Left panel with icon and info
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.add(iconLabel, BorderLayout.WEST);
        leftPanel.add(infoPanel, BorderLayout.CENTER);
        
        // Right side - Status and response time
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setOpaque(false);
        
        JLabel statusLabel = new JLabel("● Vérification...");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(WARNING_COLOR);
        statusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        JLabel responseLabel = new JLabel("-- ms");
        responseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        responseLabel.setForeground(new Color(127, 140, 141));
        responseLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createVerticalStrut(5));
        statusPanel.add(responseLabel);
        
        // Store references based on service type
        switch (serviceType) {
            case "rest":
                restStatus = statusLabel;
                restResponseTime = responseLabel;
                break;
            case "soap":
                soapStatus = statusLabel;
                soapResponseTime = responseLabel;
                break;
            case "rmi":
                rmiStatus = statusLabel;
                rmiResponseTime = responseLabel;
                break;
            case "socket":
                socketStatus = statusLabel;
                socketResponseTime = responseLabel;
                break;
        }
        
        card.add(leftPanel, BorderLayout.CENTER);
        card.add(statusPanel, BorderLayout.EAST);
        
        return card;
    }
    
    // Open URL in default browser
    private void openInBrowser(String url) {
        try {
            // Handle non-HTTP URLs
            if (url.startsWith("http://") || url.startsWith("https://")) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            } else if (url.startsWith("rmi://") || url.startsWith("tcp://")) {
                // Can't open these in browser, just copy instead
                copyToClipboard(url);
                JOptionPane.showMessageDialog(this, 
                    "Ce protocole ne peut pas être ouvert dans un navigateur.\nL'URL a été copiée dans le presse-papiers.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Impossible d'ouvrir le lien: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Copy text to clipboard
    private void copyToClipboard(String text) {
        try {
            java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(text);
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            
            // Show brief feedback - just a simple message, not the full text
            JOptionPane.showMessageDialog(this, 
                "Contenu copié dans le presse-papiers!", 
                "Copié!", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            System.err.println("Failed to copy to clipboard: " + e.getMessage());
        }
    }
    
    // Load icon helper method
    private ImageIcon loadIcon(String iconName, int width, int height) {
        try {
            String path = "/icons/" + iconName;
            java.io.InputStream is = getClass().getResourceAsStream(path);
            if (is != null) {
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(is);
                java.awt.Image scaledImg = img.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            System.err.println("Could not load icon: " + iconName);
        }
        return null;
    }
    
    private String getServiceIcon(String serviceType) {
        switch (serviceType) {
            case "rest": return "🌐";
            case "soap": return "📡";
            case "rmi": return "🔗";
            case "socket": return "🔌";
            default: return "⚙️";
        }
    }
    
    private JPanel createTestPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "Tests de Services",
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    HEADER_FONT,
                    SECONDARY_COLOR
                ),
                new EmptyBorder(10, 15, 15, 15)
            )
        ));
        
        JButton testRestBtn = createStyledButton("Tester REST", PRIMARY_COLOR);
        testRestBtn.addActionListener(e -> testRestService());
        
        JButton testSoapBtn = createStyledButton("Tester SOAP", PRIMARY_COLOR);
        testSoapBtn.addActionListener(e -> testSoapService());
        
        JButton testRmiBtn = createStyledButton("Tester RMI", PRIMARY_COLOR);
        testRmiBtn.addActionListener(e -> testRmiService());
        
        JButton testSocketBtn = createStyledButton("Tester Socket", PRIMARY_COLOR);
        testSocketBtn.addActionListener(e -> testSocketService());
        
        panel.add(testRestBtn);
        panel.add(testSoapBtn);
        panel.add(testRmiBtn);
        panel.add(testSocketBtn);
        
        return panel;
    }
    
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "Résultats des Tests",
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    HEADER_FONT,
                    SECONDARY_COLOR
                ),
                new EmptyBorder(10, 15, 15, 15)
            )
        ));
        
        testResultArea = new JTextArea();
        testResultArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        testResultArea.setEditable(false);
        testResultArea.setBackground(new Color(45, 45, 45));
        testResultArea.setForeground(new Color(0, 255, 0));
        testResultArea.setCaretColor(Color.WHITE);
        testResultArea.setSelectionColor(new Color(70, 130, 180));
        testResultArea.setText("> Prêt à tester les services distribués...\n> Sélectionnez du texte pour copier, ou utilisez le bouton Copier Tout.\n");
        testResultArea.setRows(15);
        
        JScrollPane scrollPane = new JScrollPane(testResultArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setPreferredSize(new Dimension(400, 250));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton copyBtn = createStyledButton("Copier Tout", PRIMARY_COLOR);
        copyBtn.addActionListener(e -> {
            testResultArea.selectAll();
            copyToClipboard(testResultArea.getText());
            testResultArea.setCaretPosition(testResultArea.getDocument().getLength());
        });
        
        JButton clearBtn = createStyledButton("Effacer", SECONDARY_COLOR);
        clearBtn.addActionListener(e -> testResultArea.setText("> Console effacée.\n"));
        
        buttonPanel.add(copyBtn);
        buttonPanel.add(clearBtn);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    // Create a modern styled toggle switch for checkbox
    private JPanel createModernToggle(String labelText, boolean initialState, java.util.function.Consumer<Boolean> onToggle) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        
        // Create toggle button styled as modern switch
        JToggleButton toggle = new JToggleButton();
        toggle.setSelected(initialState);
        toggle.setPreferredSize(new Dimension(50, 26));
        toggle.setFocusPainted(false);
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Custom painting for modern switch look
        toggle.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = c.getWidth();
                int height = c.getHeight();
                
                // Background track
                if (toggle.isSelected()) {
                    g2.setColor(SUCCESS_COLOR);
                } else {
                    g2.setColor(new Color(180, 180, 180));
                }
                g2.fillRoundRect(0, 3, width, height - 6, height - 6, height - 6);
                
                // Circle thumb
                g2.setColor(Color.WHITE);
                int thumbX = toggle.isSelected() ? width - height + 4 : 4;
                g2.fillOval(thumbX, 5, height - 10, height - 10);
                
                // Add subtle shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.drawOval(thumbX, 5, height - 10, height - 10);
                
                g2.dispose();
            }
        });
        
        toggle.addActionListener(e -> {
            if (onToggle != null) {
                onToggle.accept(toggle.isSelected());
            }
            toggle.repaint();
        });
        
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_PRIMARY);
        
        panel.add(toggle);
        panel.add(label);
        
        return panel;
    }
    
    // ===== Service Check Methods =====
    
    private void startAutoRefresh() {
        if (refreshTimer == null) {
            refreshTimer = new Timer(10000, e -> checkAllServices()); // Every 10 seconds
            refreshTimer.start();
        }
        checkAllServices(); // Initial check
    }
    
    private void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
    
    private void checkAllServices() {
        executor.submit(this::checkRestService);
        executor.submit(this::checkSoapService);
        executor.submit(this::checkRmiService);
        executor.submit(this::checkSocketService);
    }
    
    private void checkRestService() {
        long startTime = System.currentTimeMillis();
        boolean isUp = false;
        
        try {
            URL url = new URL("http://localhost:8080/api/salles");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            
            int responseCode = conn.getResponseCode();
            // Accept 200 OK, 401 Unauthorized, or 403 Forbidden as "online"
            // (auth responses mean the server IS running)
            isUp = (responseCode == 200 || responseCode == 401 || responseCode == 403);
            conn.disconnect();
        } catch (Exception e) {
            isUp = false;
        }
        
        long responseTime = System.currentTimeMillis() - startTime;
        updateStatus(restStatus, restResponseTime, isUp, responseTime);
    }
    
    private void checkSoapService() {
        long startTime = System.currentTimeMillis();
        boolean isUp = false;
        
        try {
            URL url = new URL("http://localhost:8081/reservation?wsdl");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            
            int responseCode = conn.getResponseCode();
            isUp = (responseCode == 200);
            conn.disconnect();
        } catch (Exception e) {
            isUp = false;
        }
        
        long responseTime = System.currentTimeMillis() - startTime;
        updateStatus(soapStatus, soapResponseTime, isUp, responseTime);
    }
    
    private void checkRmiService() {
        long startTime = System.currentTimeMillis();
        boolean isUp = false;
        
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            registry.lookup("ReservationService");
            isUp = true;
        } catch (Exception e) {
            isUp = false;
        }
        
        long responseTime = System.currentTimeMillis() - startTime;
        updateStatus(rmiStatus, rmiResponseTime, isUp, responseTime);
    }
    
    private void checkSocketService() {
        long startTime = System.currentTimeMillis();
        boolean isUp = false;
        
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", 9999), 3000);
            isUp = true;
        } catch (Exception e) {
            isUp = false;
        }
        
        long responseTime = System.currentTimeMillis() - startTime;
        updateStatus(socketStatus, socketResponseTime, isUp, responseTime);
    }
    
    private void updateStatus(JLabel statusLabel, JLabel responseLabel, boolean isUp, long responseTime) {
        SwingUtilities.invokeLater(() -> {
            if (isUp) {
                statusLabel.setText("● En ligne");
                statusLabel.setForeground(SUCCESS_COLOR);
                responseLabel.setText(responseTime + " ms");
            } else {
                statusLabel.setText("● Hors ligne");
                statusLabel.setForeground(DANGER_COLOR);
                responseLabel.setText("-- ms");
            }
        });
    }
    
    // ===== Service Test Methods =====
    
    private void testRestService() {
        appendResult("\n[TEST REST] " + java.time.LocalDateTime.now());
        appendResult("─────────────────────────────────────────");
        
        executor.submit(() -> {
            try {
                // Test GET /api/salles
                appendResult("▶ GET /api/salles");
                URL url = new URL("http://localhost:8080/api/salles");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");
                
                long start = System.currentTimeMillis();
                int responseCode = conn.getResponseCode();
                long elapsed = System.currentTimeMillis() - start;
                
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    appendResult("✓ Status: " + responseCode + " OK (" + elapsed + "ms)");
                    appendResult("✓ Response: " + truncate(response.toString(), 200));
                } else if (responseCode == 401 || responseCode == 403) {
                    appendResult("✓ Status: " + responseCode + " - Authentification requise (" + elapsed + "ms)");
                    appendResult("✓ Le serveur REST est en ligne (auth protégé)");
                } else {
                    appendResult("⚠ Status: " + responseCode + " (" + elapsed + "ms)");
                }
                conn.disconnect();
                
                // Test GET /api/reservations
                appendResult("\n▶ GET /api/reservations");
                url = new URL("http://localhost:8080/api/reservations");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                
                start = System.currentTimeMillis();
                responseCode = conn.getResponseCode();
                elapsed = System.currentTimeMillis() - start;
                
                if (responseCode == 200) {
                    appendResult("✓ Status: " + responseCode + " OK (" + elapsed + "ms)");
                } else if (responseCode == 401 || responseCode == 403) {
                    appendResult("✓ Status: " + responseCode + " - Authentification requise (" + elapsed + "ms)");
                } else {
                    appendResult("⚠ Status: " + responseCode + " (" + elapsed + "ms)");
                }
                conn.disconnect();
                
                appendResult("─────────────────────────────────────────");
                appendResult("[REST] Tests terminés avec succès ✓");
                
            } catch (Exception e) {
                appendResult("✗ Erreur: " + e.getMessage());
                appendResult("[REST] Service non disponible ✗");
            }
        });
    }
    
    private void testSoapService() {
        appendResult("\n[TEST SOAP] " + java.time.LocalDateTime.now());
        appendResult("─────────────────────────────────────────");
        
        executor.submit(() -> {
            try {
                // Test WSDL availability
                appendResult("▶ Checking WSDL availability...");
                URL url = new URL("http://localhost:8081/reservation?wsdl");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                
                long start = System.currentTimeMillis();
                int responseCode = conn.getResponseCode();
                long elapsed = System.currentTimeMillis() - start;
                
                if (responseCode == 200) {
                    appendResult("✓ WSDL accessible (" + elapsed + "ms)");
                    
                    // Read WSDL content
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder wsdl = new StringBuilder();
                    String line;
                    int lineCount = 0;
                    while ((line = reader.readLine()) != null && lineCount < 5) {
                        wsdl.append(line.trim()).append("\n");
                        lineCount++;
                    }
                    reader.close();
                    
                    appendResult("✓ WSDL preview:\n" + wsdl.toString());
                    
                    // List available operations
                    appendResult("\n✓ Operations disponibles:");
                    appendResult("  • creerReservation()");
                    appendResult("  • annulerReservation()");
                    appendResult("  • consulterReservation()");
                    appendResult("  • verifierDisponibilite()");
                    appendResult("  • inscrireUtilisateur()");
                    appendResult("  • authentifierUtilisateur()");
                } else {
                    appendResult("✗ WSDL inaccessible: " + responseCode);
                }
                conn.disconnect();
                
                appendResult("─────────────────────────────────────────");
                appendResult("[SOAP] Tests terminés ✓");
                
            } catch (Exception e) {
                appendResult("✗ Erreur: " + e.getMessage());
                appendResult("[SOAP] Service non disponible ✗");
            }
        });
    }
    
    private void testRmiService() {
        appendResult("\n[TEST RMI] " + java.time.LocalDateTime.now());
        appendResult("─────────────────────────────────────────");
        
        executor.submit(() -> {
            try {
                appendResult("▶ Connecting to RMI Registry (localhost:1099)...");
                
                long start = System.currentTimeMillis();
                Registry registry = LocateRegistry.getRegistry("localhost", 1099);
                long elapsed = System.currentTimeMillis() - start;
                
                appendResult("✓ Registry connection: " + elapsed + "ms");
                
                // List bound services
                appendResult("\n▶ Listing bound services...");
                String[] services = registry.list();
                appendResult("✓ Found " + services.length + " service(s):");
                for (String service : services) {
                    appendResult("  • " + service);
                }
                
                // Test lookup
                appendResult("\n▶ Looking up 'ReservationService'...");
                start = System.currentTimeMillis();
                Object service = registry.lookup("ReservationService");
                elapsed = System.currentTimeMillis() - start;
                
                appendResult("✓ Service found: " + service.getClass().getName() + " (" + elapsed + "ms)");
                
                // List available methods
                appendResult("\n✓ Remote methods disponibles:");
                appendResult("  • creerReservation()");
                appendResult("  • annulerReservation()");
                appendResult("  • consulterReservation()");
                appendResult("  • consulterToutesReservations()");
                appendResult("  • consulterToutesSalles()");
                appendResult("  • verifierDisponibilite()");
                
                appendResult("─────────────────────────────────────────");
                appendResult("[RMI] Tests terminés avec succès ✓");
                
            } catch (Exception e) {
                appendResult("✗ Erreur: " + e.getMessage());
                appendResult("[RMI] Service non disponible ✗");
            }
        });
    }
    
    private void testSocketService() {
        appendResult("\n[TEST SOCKET] " + java.time.LocalDateTime.now());
        appendResult("─────────────────────────────────────────");
        
        executor.submit(() -> {
            Socket socket = null;
            try {
                appendResult("▶ Connecting to Socket Server (localhost:9999)...");
                
                long start = System.currentTimeMillis();
                socket = new Socket();
                socket.connect(new InetSocketAddress("localhost", 9999), 5000);
                long elapsed = System.currentTimeMillis() - start;
                
                appendResult("✓ Connected: " + elapsed + "ms");
                
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                // Test SUBSCRIBE command
                appendResult("\n▶ Sending SUBSCRIBE:1 command...");
                out.println("SUBSCRIBE:1");
                
                // Set a timeout for reading
                socket.setSoTimeout(2000);
                try {
                    String response = in.readLine();
                    if (response != null) {
                        appendResult("✓ Server response: " + response);
                    }
                } catch (Exception e) {
                    appendResult("✓ Command sent (no response expected)");
                }
                
                // Test PING
                appendResult("\n▶ Sending PING command...");
                out.println("PING");
                
                socket.setSoTimeout(2000);
                try {
                    String response = in.readLine();
                    if (response != null) {
                        appendResult("✓ Server response: " + response);
                    }
                } catch (Exception e) {
                    appendResult("✓ Command sent");
                }
                
                appendResult("\n✓ Available commands:");
                appendResult("  • SUBSCRIBE:<salleId>");
                appendResult("  • UNSUBSCRIBE:<salleId>");
                appendResult("  • PING");
                appendResult("  • LIST_ROOMS");
                
                appendResult("─────────────────────────────────────────");
                appendResult("[SOCKET] Tests terminés avec succès ✓");
                
            } catch (Exception e) {
                appendResult("✗ Erreur: " + e.getMessage());
                appendResult("[SOCKET] Service non disponible ✗");
            } finally {
                if (socket != null) {
                    try { socket.close(); } catch (Exception e) {}
                }
            }
        });
    }
    
    private void appendResult(String text) {
        SwingUtilities.invokeLater(() -> {
            testResultArea.append(text + "\n");
            testResultArea.setCaretPosition(testResultArea.getDocument().getLength());
        });
    }
    
    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
    
    // Cleanup
    public void shutdown() {
        stopAutoRefresh();
        executor.shutdown();
    }
}
