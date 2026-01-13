package com.reservation.gui;

import com.reservation.dao.*;
import com.reservation.model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Statistics Dashboard Panel
 * Shows reservation statistics, room usage, and user activity
 */
public class StatisticsDashboard extends JPanel {
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color INFO_COLOR = new Color(52, 152, 219);
    private static final Color PURPLE_COLOR = new Color(155, 89, 182);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font STAT_FONT = new Font("Segoe UI", Font.BOLD, 32);
    
    private ReservationDAO reservationDAO = new ReservationDAO();
    private SalleDAO salleDAO = new SalleDAO();
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    
    // Stat labels for updating
    private JLabel totalReservationsLabel;
    private JLabel totalRoomsLabel;
    private JLabel totalUsersLabel;
    private JLabel todayReservationsLabel;
    private JLabel confirmedLabel;
    private JLabel cancelledLabel;
    private JPanel roomUsagePanel;
    private JPanel activityPanel;
    
    public StatisticsDashboard() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        initComponents();
        refreshStatistics();
    }
    
    private void initComponents() {
        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BACKGROUND_COLOR);
        
        // Top section - Key metrics
        JPanel metricsPanel = createMetricsPanel();
        metricsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(metricsPanel);
        mainContent.add(Box.createVerticalStrut(15));
        
        // Center section - Charts and details
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setOpaque(false);
        centerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        centerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        centerPanel.add(createRoomUsagePanel());
        centerPanel.add(createActivityPanel());
        
        mainContent.add(centerPanel);
        mainContent.add(Box.createVerticalGlue());
        
        // Wrap in scroll pane
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel titleLabel = new JLabel("📊 Tableau de Bord Statistiques");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(SECONDARY_COLOR);
        
        JButton refreshBtn = createStyledButton("🔄 Actualiser", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> refreshStatistics());
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 12, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        
        // Create metric cards
        JPanel totalReservationsCard = createMetricCard("Total Réservations", "0", PRIMARY_COLOR, "📅");
        totalReservationsLabel = (JLabel) ((JPanel) totalReservationsCard.getComponent(1)).getComponent(0);
        
        JPanel totalRoomsCard = createMetricCard("Total Salles", "0", SUCCESS_COLOR, "🏠");
        totalRoomsLabel = (JLabel) ((JPanel) totalRoomsCard.getComponent(1)).getComponent(0);
        
        JPanel totalUsersCard = createMetricCard("Utilisateurs", "0", INFO_COLOR, "👥");
        totalUsersLabel = (JLabel) ((JPanel) totalUsersCard.getComponent(1)).getComponent(0);
        
        JPanel todayCard = createMetricCard("Aujourd'hui", "0", PURPLE_COLOR, "📆");
        todayReservationsLabel = (JLabel) ((JPanel) todayCard.getComponent(1)).getComponent(0);
        
        JPanel confirmedCard = createMetricCard("Confirmées", "0", SUCCESS_COLOR, "✓");
        confirmedLabel = (JLabel) ((JPanel) confirmedCard.getComponent(1)).getComponent(0);
        
        JPanel cancelledCard = createMetricCard("Annulées", "0", DANGER_COLOR, "✗");
        cancelledLabel = (JLabel) ((JPanel) cancelledCard.getComponent(1)).getComponent(0);
        
        panel.add(totalReservationsCard);
        panel.add(totalRoomsCard);
        panel.add(totalUsersCard);
        panel.add(todayCard);
        panel.add(confirmedCard);
        panel.add(cancelledCard);
        
        return panel;
    }
    
    private JPanel createMetricCard(String title, String value, Color accentColor, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Icon and title
        JLabel titleLabel = new JLabel(icon + " " + title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(127, 140, 141));
        
        // Value
        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valuePanel.setOpaque(false);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(STAT_FONT);
        valueLabel.setForeground(accentColor);
        valuePanel.add(valueLabel);
        
        // Accent bar
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 4));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        card.add(accentBar, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createRoomUsagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel("🏠 Utilisation des Salles");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(SECONDARY_COLOR);
        
        roomUsagePanel = new JPanel();
        roomUsagePanel.setLayout(new BoxLayout(roomUsagePanel, BoxLayout.Y_AXIS));
        roomUsagePanel.setOpaque(false);
        
        JScrollPane scrollPane = new JScrollPane(roomUsagePanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel("📈 Activité Récente");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(SECONDARY_COLOR);
        
        activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setOpaque(false);
        
        JScrollPane scrollPane = new JScrollPane(activityPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createUsageBar(String roomName, int reservations, int maxReservations, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(5, 0, 5, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        JLabel nameLabel = new JLabel(roomName);
        nameLabel.setFont(BODY_FONT);
        nameLabel.setForeground(SECONDARY_COLOR);
        nameLabel.setPreferredSize(new Dimension(120, 25));
        
        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, maxReservations > 0 ? maxReservations : 1);
        progressBar.setValue(reservations);
        progressBar.setStringPainted(true);
        progressBar.setString(reservations + " réservations");
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        progressBar.setForeground(color);
        progressBar.setBackground(new Color(236, 240, 241));
        progressBar.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        panel.add(nameLabel, BorderLayout.WEST);
        panel.add(progressBar, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createActivityItem(String action, String details, String time, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, color),
            new EmptyBorder(8, 10, 8, 5)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel actionLabel = new JLabel(action);
        actionLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        actionLabel.setForeground(SECONDARY_COLOR);
        
        JLabel detailsLabel = new JLabel(details);
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detailsLabel.setForeground(new Color(127, 140, 141));
        
        textPanel.add(actionLabel);
        textPanel.add(detailsLabel);
        
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        timeLabel.setForeground(new Color(180, 180, 180));
        
        panel.add(textPanel, BorderLayout.CENTER);
        panel.add(timeLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Refresh all statistics
     */
    public void refreshStatistics() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    // Get all data
                    List<Reservation> allReservations = reservationDAO.trouverToutes();
                    List<Salle> allRooms = salleDAO.trouverToutes();
                    List<Utilisateur> allUsers = utilisateurDAO.trouverTous();
                    
                    // Calculate statistics
                    int totalReservations = allReservations.size();
                    int totalRooms = allRooms.size();
                    int totalUsers = allUsers.size();
                    
                    // Today's reservations
                    Date today = new Date(System.currentTimeMillis());
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    String todayStr = sdf.format(today);
                    
                    long todayCount = allReservations.stream()
                        .filter(r -> sdf.format(r.getDateReservation()).equals(todayStr))
                        .count();
                    
                    // Status counts
                    long confirmedCount = allReservations.stream()
                        .filter(r -> "CONFIRMEE".equals(r.getStatut()))
                        .count();
                    
                    long cancelledCount = allReservations.stream()
                        .filter(r -> "ANNULEE".equals(r.getStatut()))
                        .count();
                    
                    // Room usage
                    Map<Integer, Integer> roomUsage = new HashMap<>();
                    for (Reservation r : allReservations) {
                        roomUsage.merge(r.getSalleId(), 1, Integer::sum);
                    }
                    
                    // Update UI
                    SwingUtilities.invokeLater(() -> {
                        totalReservationsLabel.setText(String.valueOf(totalReservations));
                        totalRoomsLabel.setText(String.valueOf(totalRooms));
                        totalUsersLabel.setText(String.valueOf(totalUsers));
                        todayReservationsLabel.setText(String.valueOf(todayCount));
                        confirmedLabel.setText(String.valueOf(confirmedCount));
                        cancelledLabel.setText(String.valueOf(cancelledCount));
                        
                        // Update room usage panel
                        roomUsagePanel.removeAll();
                        int maxUsage = roomUsage.values().stream().max(Integer::compare).orElse(1);
                        
                        Color[] colors = {PRIMARY_COLOR, SUCCESS_COLOR, INFO_COLOR, PURPLE_COLOR, WARNING_COLOR};
                        int colorIndex = 0;
                        
                        for (Salle salle : allRooms) {
                            int usage = roomUsage.getOrDefault(salle.getId(), 0);
                            roomUsagePanel.add(createUsageBar(
                                salle.getNom(),
                                usage,
                                maxUsage,
                                colors[colorIndex % colors.length]
                            ));
                            colorIndex++;
                        }
                        
                        // Update activity panel
                        activityPanel.removeAll();
                        
                        // Sort reservations by date (most recent first)
                        List<Reservation> recentReservations = new ArrayList<>(allReservations);
                        recentReservations.sort((a, b) -> b.getDateReservation().compareTo(a.getDateReservation()));
                        
                        int count = 0;
                        for (Reservation r : recentReservations) {
                            if (count >= 10) break;
                            
                            String action = "CONFIRMEE".equals(r.getStatut()) ? "Réservation confirmée" : "Réservation annulée";
                            String roomName = allRooms.stream()
                                .filter(s -> s.getId() == r.getSalleId())
                                .map(Salle::getNom)
                                .findFirst()
                                .orElse("Salle " + r.getSalleId());
                            
                            String details = roomName + " - " + sdf.format(r.getDateReservation());
                            Color color = "CONFIRMEE".equals(r.getStatut()) ? SUCCESS_COLOR : DANGER_COLOR;
                            
                            activityPanel.add(createActivityItem(action, details, 
                                r.getHeureDebut() + " - " + r.getHeureFin(), color));
                            activityPanel.add(Box.createVerticalStrut(5));
                            count++;
                        }
                        
                        roomUsagePanel.revalidate();
                        roomUsagePanel.repaint();
                        activityPanel.revalidate();
                        activityPanel.repaint();
                    });
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
        
        worker.execute();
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
}
