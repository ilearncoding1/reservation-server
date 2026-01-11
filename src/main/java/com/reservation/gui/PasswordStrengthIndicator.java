package com.reservation.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Password Strength Indicator Component
 * Shows visual feedback on password strength
 */
public class PasswordStrengthIndicator extends JPanel {
    
    private JProgressBar strengthBar;
    private JLabel strengthLabel;
    private int strength = 0;
    
    private static final Color WEAK_COLOR = new Color(231, 76, 60);      // Red
    private static final Color FAIR_COLOR = new Color(241, 196, 15);     // Yellow
    private static final Color GOOD_COLOR = new Color(52, 152, 219);     // Blue
    private static final Color STRONG_COLOR = new Color(39, 174, 96);    // Green
    
    public PasswordStrengthIndicator() {
        setLayout(new BorderLayout(5, 0));
        setOpaque(false);
        setPreferredSize(new Dimension(200, 20));
        
        strengthBar = new JProgressBar(0, 100);
        strengthBar.setStringPainted(false);
        strengthBar.setBorderPainted(false);
        strengthBar.setPreferredSize(new Dimension(120, 8));
        strengthBar.setBackground(new Color(220, 220, 220));
        
        strengthLabel = new JLabel("Faible");
        strengthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        strengthLabel.setForeground(WEAK_COLOR);
        
        add(strengthBar, BorderLayout.CENTER);
        add(strengthLabel, BorderLayout.EAST);
    }
    
    /**
     * Calculate and update password strength
     */
    public void updateStrength(String password) {
        strength = calculateStrength(password);
        strengthBar.setValue(strength);
        
        if (strength < 25) {
            strengthBar.setForeground(WEAK_COLOR);
            strengthLabel.setText("Faible");
            strengthLabel.setForeground(WEAK_COLOR);
        } else if (strength < 50) {
            strengthBar.setForeground(FAIR_COLOR);
            strengthLabel.setText("Moyen");
            strengthLabel.setForeground(FAIR_COLOR);
        } else if (strength < 75) {
            strengthBar.setForeground(GOOD_COLOR);
            strengthLabel.setText("Bon");
            strengthLabel.setForeground(GOOD_COLOR);
        } else {
            strengthBar.setForeground(STRONG_COLOR);
            strengthLabel.setText("Fort");
            strengthLabel.setForeground(STRONG_COLOR);
        }
    }
    
    /**
     * Calculate password strength score (0-100)
     */
    private int calculateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        
        int score = 0;
        
        // Length score (up to 30 points)
        score += Math.min(password.length() * 3, 30);
        
        // Has lowercase (10 points)
        if (password.matches(".*[a-z].*")) {
            score += 10;
        }
        
        // Has uppercase (15 points)
        if (password.matches(".*[A-Z].*")) {
            score += 15;
        }
        
        // Has digit (15 points)
        if (password.matches(".*\\d.*")) {
            score += 15;
        }
        
        // Has special character (20 points)
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            score += 20;
        }
        
        // Variety bonus (10 points)
        int variety = 0;
        if (password.matches(".*[a-z].*")) variety++;
        if (password.matches(".*[A-Z].*")) variety++;
        if (password.matches(".*\\d.*")) variety++;
        if (password.matches(".*[^a-zA-Z0-9].*")) variety++;
        if (variety >= 3) {
            score += 10;
        }
        
        return Math.min(score, 100);
    }
    
    public int getStrength() {
        return strength;
    }
    
    public boolean isStrong() {
        return strength >= 50;
    }
}
