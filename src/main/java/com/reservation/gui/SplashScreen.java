package com.reservation.gui;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Animated Splash Screen for the Reservation System
 */
public class SplashScreen extends JWindow {
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private static final Color ACCENT_COLOR = new Color(39, 174, 96);
    
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private int progress = 0;
    
    public SplashScreen() {
        setSize(500, 350);
        setLocationRelativeTo(null);
        
        // Make window rounded
        setShape(new RoundRectangle2D.Double(0, 0, 500, 350, 20, 20));
        
        createContent();
    }
    
    // Load icon from resources
    private ImageIcon loadIcon(String iconName, int width, int height) {
        try {
            String path = "/icons/" + iconName;
            InputStream is = getClass().getResourceAsStream(path);
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            System.err.println("Could not load icon: " + iconName);
        }
        return null;
    }
    
    private void createContent() {
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, PRIMARY_COLOR,
                    0, getHeight(), SECONDARY_COLOR
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Top panel with logo
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        // Logo icon - try to load custom icon, fallback to emoji
        JLabel logoLabel;
        ImageIcon logoIcon = loadIcon("logo_ic.png", 64, 64);
        if (logoIcon != null) {
            logoLabel = new JLabel(logoIcon);
        } else {
            logoLabel = new JLabel("🏢");
            logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
            logoLabel.setForeground(Color.WHITE);
        }
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App name
        JLabel titleLabel = new JLabel("RéservaSalle");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Tagline
        JLabel taglineLabel = new JLabel("Système de Gestion de Salles de Réunion");
        taglineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taglineLabel.setForeground(new Color(255, 255, 255, 200));
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        topPanel.add(logoLabel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(taglineLabel);
        
        // Center panel with animated dots
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(Box.createVerticalGlue());
        
        // Loading animation panel
        JPanel dotsPanel = new LoadingDotsPanel();
        dotsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(dotsPanel);
        centerPanel.add(Box.createVerticalGlue());
        
        // Bottom panel with progress
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        
        // Status label
        statusLabel = new JLabel("Initialisation...");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(255, 255, 255, 180));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(ACCENT_COLOR);
        progressBar.setBackground(new Color(255, 255, 255, 50));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(400, 8));
        progressBar.setMaximumSize(new Dimension(400, 8));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Version label
        JLabel versionLabel = new JLabel("Version 1.0.0 | © 2026");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(255, 255, 255, 120));
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        bottomPanel.add(statusLabel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(progressBar);
        bottomPanel.add(Box.createVerticalStrut(15));
        bottomPanel.add(versionLabel);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    public void setStatus(String status) {
        statusLabel.setText(status);
    }
    
    public void setProgress(int value) {
        progress = value;
        progressBar.setValue(value);
    }
    
    public void incrementProgress(int amount) {
        progress += amount;
        progressBar.setValue(progress);
    }
    
    /**
     * Animated loading dots panel
     */
    private class LoadingDotsPanel extends JPanel {
        private int[] dotAlpha = {255, 150, 80};
        private Timer animationTimer;
        
        public LoadingDotsPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 30));
            
            animationTimer = new Timer(300, e -> {
                // Rotate alphas
                int temp = dotAlpha[2];
                dotAlpha[2] = dotAlpha[1];
                dotAlpha[1] = dotAlpha[0];
                dotAlpha[0] = temp;
                repaint();
            });
            animationTimer.start();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int dotSize = 12;
            int spacing = 25;
            int startX = (getWidth() - (3 * dotSize + 2 * spacing)) / 2;
            int y = (getHeight() - dotSize) / 2;
            
            for (int i = 0; i < 3; i++) {
                g2d.setColor(new Color(255, 255, 255, dotAlpha[i]));
                g2d.fillOval(startX + i * (dotSize + spacing), y, dotSize, dotSize);
            }
        }
        
        public void stopAnimation() {
            if (animationTimer != null) {
                animationTimer.stop();
            }
        }
    }
    
    /**
     * Show splash and run loading tasks
     */
    public static void showSplash(Runnable onComplete) {
        SplashScreen splash = new SplashScreen();
        splash.setVisible(true);
        
        // Simulate loading with progress
        new Thread(() -> {
            try {
                splash.setStatus("Chargement des ressources...");
                splash.setProgress(10);
                Thread.sleep(400);
                
                splash.setStatus("Connexion à la base de données...");
                splash.setProgress(30);
                Thread.sleep(500);
                
                splash.setStatus("Chargement des modules...");
                splash.setProgress(50);
                Thread.sleep(400);
                
                splash.setStatus("Initialisation de l'interface...");
                splash.setProgress(70);
                Thread.sleep(400);
                
                splash.setStatus("Finalisation...");
                splash.setProgress(90);
                Thread.sleep(300);
                
                splash.setProgress(100);
                splash.setStatus("Prêt!");
                Thread.sleep(200);
                
                // Close splash and show main app
                SwingUtilities.invokeLater(() -> {
                    splash.dispose();
                    onComplete.run();
                });
                
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
