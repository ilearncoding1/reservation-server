package com.reservation.gui;



import com.reservation.dao.*;

import com.reservation.model.*;

import com.reservation.socket.NotificationSender;



import javax.swing.*;

import javax.swing.border.*;

import javax.swing.filechooser.FileNameExtensionFilter;

import javax.swing.table.*;

import java.awt.*;

import java.awt.event.*;

import java.awt.image.BufferedImage;

import java.io.*;

import java.nio.charset.StandardCharsets;

import java.sql.Date;

import java.sql.Time;

import java.text.SimpleDateFormat;

import java.util.List;

import javax.imageio.ImageIO;

import java.io.IOException;

import java.io.InputStream;



/**

* Modern Styled Swing GUI Dashboard for Reservation System

*/

public class ReservationDashboard extends JFrame {


private static final long serialVersionUID = 1L;


// Modern Color Scheme

private static final Color PRIMARY_COLOR = new Color(41, 128, 185); // Blue

private static final Color PRIMARY_DARK = new Color(31, 97, 141); // Dark Blue

private static final Color SECONDARY_COLOR = new Color(52, 73, 94); // Dark Gray

private static final Color SUCCESS_COLOR = new Color(39, 174, 96); // Green

private static final Color WARNING_COLOR = new Color(241, 196, 15); // Yellow

private static final Color DANGER_COLOR = new Color(231, 76, 60); // Red

private static final Color BACKGROUND_COLOR = new Color(236, 240, 241); // Light Gray

private static final Color CARD_COLOR = Color.WHITE;

private static final Color TEXT_PRIMARY = new Color(44, 62, 80); // Dark Text

private static final Color TEXT_SECONDARY = new Color(127, 140, 141); // Gray Text


// Modern Fonts

private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);

private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);

private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);


// DAOs

private SalleDAO salleDAO = new SalleDAO();

private ReservationDAO reservationDAO = new ReservationDAO();

private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

private NotificationSubscriptionDAO notificationSubscriptionDAO = new NotificationSubscriptionDAO();


// Current user

private Utilisateur currentUser;


// UI Components
private JTabbedPane tabbedPane;
private JTable sallesTable;
private JTable reservationsTable;
private JTable usersTable;
private DefaultTableModel sallesTableModel;

// Real-time notification client
private NotificationClient notificationClient;

private DefaultTableModel reservationsTableModel;

private DefaultTableModel usersTableModel;


public ReservationDashboard() {

setTitle("Systeme de Reservation de Salles de Reunion");

setSize(1400, 850);

setMinimumSize(new Dimension(1100, 700));

setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

setLocationRelativeTo(null);

getContentPane().setBackground(BACKGROUND_COLOR);

// Set app icon for taskbar
try {
    InputStream iconStream = getClass().getResourceAsStream("/icons/app_icon.png");
    if (iconStream != null) {
        Image iconImage = ImageIO.read(iconStream);
        iconStream.close();
        if (iconImage != null) {
            setIconImage(iconImage);
        }
    }
} catch (Exception e) {
    // Ignore - will use default icon
}

// Show login dialog first

if (!showLoginDialog()) {

System.exit(0);

}


initComponents();

loadData();

setupKeyboardShortcuts();

}


// Setup keyboard shortcuts
private void setupKeyboardShortcuts() {
    // Global keyboard shortcuts
    KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
        if (e.getID() == KeyEvent.KEY_PRESSED && e.isControlDown()) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_1: // Ctrl+1 - Salles tab
                    tabbedPane.setSelectedIndex(0);
                    return true;
                case KeyEvent.VK_2: // Ctrl+2 - Reservations tab
                    tabbedPane.setSelectedIndex(1);
                    return true;
                case KeyEvent.VK_3: // Ctrl+3 - Users tab (admin only)
                    if (tabbedPane.getTabCount() > 2) tabbedPane.setSelectedIndex(2);
                    return true;
                case KeyEvent.VK_4: // Ctrl+4 - Admin tab (admin only)
                    if (tabbedPane.getTabCount() > 3) tabbedPane.setSelectedIndex(3);
                    return true;
                case KeyEvent.VK_R: // Ctrl+R - Refresh
                    loadData();
                    showStyledMessage("Actualisation", "Données actualisées!", SUCCESS_COLOR);
                    return true;
                case KeyEvent.VK_N: // Ctrl+N - New reservation
                    createNewReservation();
                    return true;
                case KeyEvent.VK_E: // Ctrl+E - Export
                    if (tabbedPane.getSelectedIndex() == 0) {
                        exportTableToCSV(sallesTable, "salles");
                    } else if (tabbedPane.getSelectedIndex() == 1) {
                        exportTableToCSV(reservationsTable, "reservations");
                    } else if (tabbedPane.getSelectedIndex() == 2 && usersTable != null) {
                        exportTableToCSV(usersTable, "utilisateurs");
                    } else {
                        showStyledMessage("Export", "Aucune table à exporter sur cet onglet.", WARNING_COLOR);
                    }
                    return true;
                case KeyEvent.VK_Q: // Ctrl+Q - Quit
                    int confirm = showStyledConfirmDialog("Quitter", 
                        "Êtes-vous sûr de vouloir quitter l'application?", DANGER_COLOR);
                    if (confirm == JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                    return true;
            }
        }
        // F5 - Refresh
        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_F5) {
            loadData();
            showStyledMessage("Actualisation", "Données actualisées!", SUCCESS_COLOR);
            return true;
        }
        return false;
    });
}


private boolean showLoginDialog() {

// Create custom login dialog

JDialog loginDialog = new JDialog((Frame) null, "Connexion", true);

loginDialog.setSize(400, 500);

loginDialog.setLocationRelativeTo(null);

loginDialog.setUndecorated(false);

// Set app icon for taskbar
ImageIcon appIcon = loadIcon("app_icon.png", 64, 64);
if (appIcon != null) {
    loginDialog.setIconImage(appIcon.getImage());
}


// Main panel with gradient-like background

JPanel mainPanel = new JPanel(new BorderLayout());

mainPanel.setBackground(PRIMARY_COLOR);


// Header panel

JPanel headerPanel = new JPanel();

headerPanel.setBackground(PRIMARY_COLOR);

headerPanel.setBorder(new EmptyBorder(40, 20, 20, 20));

headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));


JLabel iconLabel = new JLabel(loadIcon("logo_ic.png", 64, 64));

iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);


JLabel titleLabel = new JLabel("Réservation de Salles");

titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

titleLabel.setForeground(Color.WHITE);

titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);


JLabel subtitleLabel = new JLabel("Connectez-vous pour continuer");

subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

subtitleLabel.setForeground(new Color(255, 255, 255, 200));

subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);


headerPanel.add(iconLabel);

headerPanel.add(Box.createVerticalStrut(10));

headerPanel.add(titleLabel);

headerPanel.add(Box.createVerticalStrut(5));

headerPanel.add(subtitleLabel);


// Form panel

JPanel formPanel = new JPanel();

formPanel.setBackground(Color.WHITE);

formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));


// Email label with icon
JPanel emailLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
emailLabelPanel.setBackground(Color.WHITE);
emailLabelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
JLabel emailIconLabel = new JLabel(loadIcon("email_ic.png", 16, 16));
JLabel emailTextLabel = new JLabel("Email");
emailTextLabel.setFont(BODY_FONT);
emailTextLabel.setForeground(TEXT_SECONDARY);
emailLabelPanel.add(emailIconLabel);
emailLabelPanel.add(emailTextLabel);


JTextField emailField = new JTextField();

emailField.setFont(BODY_FONT);

emailField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(12, 15, 12, 15)

));

emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

emailField.setAlignmentX(Component.LEFT_ALIGNMENT);


// Password label with icon
JPanel passwordLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
passwordLabelPanel.setBackground(Color.WHITE);
passwordLabelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
JLabel passwordIconLabel = new JLabel(loadIcon("password_ic.png", 16, 16));
JLabel passwordTextLabel = new JLabel("Mot de passe");
passwordTextLabel.setFont(BODY_FONT);
passwordTextLabel.setForeground(TEXT_SECONDARY);
passwordLabelPanel.add(passwordIconLabel);
passwordLabelPanel.add(passwordTextLabel);


JPasswordField passwordField = new JPasswordField();

passwordField.setFont(BODY_FONT);

passwordField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(12, 15, 12, 15)

));

passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);


// Password field panel with show password button beside it
JPanel passwordFieldPanel = new JPanel(new BorderLayout(5, 0));
passwordFieldPanel.setBackground(Color.WHITE);
passwordFieldPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
passwordFieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

JButton showPassBtn = new JButton(loadIcon("show-password_.png", 20, 20));
showPassBtn.setPreferredSize(new Dimension(45, 45));
showPassBtn.setBackground(new Color(236, 240, 241));
showPassBtn.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
showPassBtn.setFocusPainted(false);
showPassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
showPassBtn.setToolTipText("Afficher/Masquer le mot de passe");
final boolean[] passVisible = {false};
showPassBtn.addActionListener(e -> {
    passVisible[0] = !passVisible[0];
    if (passVisible[0]) {
        passwordField.setEchoChar((char) 0);
    } else {
        passwordField.setEchoChar('•');
    }
});

passwordFieldPanel.add(passwordField, BorderLayout.CENTER);
passwordFieldPanel.add(showPassBtn, BorderLayout.EAST);


formPanel.add(emailLabelPanel);

formPanel.add(Box.createVerticalStrut(8));

formPanel.add(emailField);

formPanel.add(Box.createVerticalStrut(20));

formPanel.add(passwordLabelPanel);

formPanel.add(Box.createVerticalStrut(8));

formPanel.add(passwordFieldPanel);

formPanel.add(Box.createVerticalStrut(20));


// Buttons

JButton loginButton = createStyledButton("Se Connecter", SUCCESS_COLOR);

loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));


final boolean[] loginSuccess = {false};


loginButton.addActionListener(e -> {

String email = emailField.getText().trim();

String password = new String(passwordField.getPassword());


currentUser = utilisateurDAO.authentifier(email, password);

if (currentUser != null) {

loginSuccess[0] = true;

loginDialog.dispose();

} else {

// Shake effect on error

Point originalLocation = loginDialog.getLocation();

Timer shakeTimer = new Timer(50, null);

final int[] shakeCount = {0};

shakeTimer.addActionListener(evt -> {

if (shakeCount[0] < 6) {

int offset = (shakeCount[0] % 2 == 0) ? 10 : -10;

loginDialog.setLocation(originalLocation.x + offset, originalLocation.y);

shakeCount[0]++;

} else {

loginDialog.setLocation(originalLocation);

shakeTimer.stop();

}

});

shakeTimer.start();


JOptionPane.showMessageDialog(loginDialog,

"Email ou mot de passe incorrect!",

"Erreur", JOptionPane.ERROR_MESSAGE);

}

});


// Enter key to login

passwordField.addActionListener(e -> loginButton.doClick());


formPanel.add(loginButton);


// Footer

JPanel footerPanel = new JPanel();

footerPanel.setBackground(Color.WHITE);

footerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

JLabel footerLabel = new JLabel("© 2026 Système de Réservation");

footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

footerLabel.setForeground(TEXT_SECONDARY);

footerPanel.add(footerLabel);


mainPanel.add(headerPanel, BorderLayout.NORTH);

mainPanel.add(formPanel, BorderLayout.CENTER);

mainPanel.add(footerPanel, BorderLayout.SOUTH);


loginDialog.setContentPane(mainPanel);

loginDialog.setVisible(true);


return loginSuccess[0];

}


// Create modern styled button

private JButton createStyledButton(String text, Color bgColor) {

JButton button = new JButton(text);

button.setFont(BUTTON_FONT);

button.setForeground(Color.WHITE);

button.setBackground(bgColor);

button.setOpaque(true);

button.setContentAreaFilled(true);

button.setBorderPainted(false);

button.setBorder(new EmptyBorder(10, 20, 10, 20));

button.setFocusPainted(false);

button.setCursor(new Cursor(Cursor.HAND_CURSOR));


// Hover effect

button.addMouseListener(new MouseAdapter() {

Color originalColor = bgColor;

@Override

public void mouseEntered(MouseEvent e) {

button.setBackground(originalColor.brighter());

}

@Override

public void mouseExited(MouseEvent e) {

button.setBackground(originalColor);

}

@Override

public void mousePressed(MouseEvent e) {

button.setBackground(originalColor.darker());

}

@Override

public void mouseReleased(MouseEvent e) {

button.setBackground(originalColor);

}

});


return button;

}


// Create styled button with custom icon

private JButton createStyledButton(String text, Color bgColor, String iconPath) {

JButton button = createStyledButton(text, bgColor);

ImageIcon icon = loadIcon(iconPath, 16, 16);

if (icon != null) {

button.setIcon(icon);

button.setIconTextGap(8);

button.setHorizontalTextPosition(SwingConstants.RIGHT);

button.setHorizontalAlignment(SwingConstants.CENTER);

}

return button;

}


// Load icon from resources/icons folder

// Place your downloaded icons in: src/main/resources/icons/

// Example: src/main/resources/icons/refresh.png

private ImageIcon loadIcon(String iconName, int width, int height) {

try {

// Try to load from resources/icons folder

String path = "/icons/" + iconName;

InputStream is = getClass().getResourceAsStream(path);

if (is != null) {

BufferedImage img = ImageIO.read(is);

Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);

return new ImageIcon(scaledImg);

}

} catch (IOException e) {

System.err.println("Could not load icon: " + iconName);

}

return null;

}


// Load icon with default size (20x20)

private ImageIcon loadIcon(String iconName) {

return loadIcon(iconName, 20, 20);

}

// Create a modern styled toggle switch
private JPanel createModernToggleSwitch(String labelText, boolean initialState, java.util.function.Consumer<Boolean> onToggle) {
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


private void initComponents() {

// Create main container

JPanel mainContainer = new JPanel(new BorderLayout());

mainContainer.setBackground(BACKGROUND_COLOR);


// Create modern header panel

JPanel headerPanel = createHeaderPanel();

mainContainer.add(headerPanel, BorderLayout.NORTH);


// Main tabbed pane with custom styling

tabbedPane = new JTabbedPane();

tabbedPane.setFont(HEADER_FONT);

tabbedPane.setBackground(BACKGROUND_COLOR);

tabbedPane.setBorder(new EmptyBorder(10, 15, 15, 15));

// Initialize notification client and auto-connect
notificationClient = new NotificationClient();

// Initialize notification subscriptions table
notificationSubscriptionDAO.initTable();

autoConnectNotifications();

// Dashboard tab (first - homepage with stats)
tabbedPane.addTab("Tableau de Bord", loadIcon("stats_ic.png", 20, 20), createDashboardPanel());

// Salles tab
tabbedPane.addTab("Salles", loadIcon("booking_ic.png", 20, 20), createSallesPanel());

// Reservations tab
tabbedPane.addTab("Réservations", loadIcon("calender_ic.png", 20, 20), createReservationsPanel());

// Settings tab (for all users - includes notifications)
tabbedPane.addTab("Paramètres", loadIcon("settings_ic.png", 20, 20), createSettingsPanel());

// Admin tabs (only for admins)
if (currentUser != null && "ADMIN".equals(currentUser.getRole())) {
    tabbedPane.addTab("Utilisateurs", loadIcon("users_ic.png", 20, 20), createUsersPanel());
    tabbedPane.addTab("Administration", loadIcon("settings_ic.png", 20, 20), createAdminPanel());
    tabbedPane.addTab("Services", loadIcon("server_ic.png", 20, 20), createServicesPanel());
}


mainContainer.add(tabbedPane, BorderLayout.CENTER);


// Modern status bar

JPanel statusBar = new JPanel(new BorderLayout());

statusBar.setBackground(SECONDARY_COLOR);

statusBar.setBorder(new EmptyBorder(10, 20, 10, 20));


JLabel statusLabel = new JLabel("Connecte: " + currentUser.getPrenom() + " " + currentUser.getNom() +

" (" + currentUser.getRole() + ")");

statusLabel.setIcon(loadIcon("success_ic.png", 16, 16));

statusLabel.setForeground(Color.WHITE);

statusLabel.setFont(BODY_FONT);


// Center panel with shortcuts hint
JPanel centerStatusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
centerStatusPanel.setOpaque(false);
JLabel shortcutsLabel = new JLabel("Raccourcis: Ctrl+N (Nouvelle) | Ctrl+R (Actualiser) | Ctrl+E (Exporter) | F5 (Refresh)");
shortcutsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
shortcutsLabel.setForeground(new Color(255, 255, 255, 140));
centerStatusPanel.add(shortcutsLabel);


JLabel timeLabel = new JLabel(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));

timeLabel.setForeground(new Color(255, 255, 255, 180));

timeLabel.setFont(BODY_FONT);


statusBar.add(statusLabel, BorderLayout.WEST);

statusBar.add(centerStatusPanel, BorderLayout.CENTER);

statusBar.add(timeLabel, BorderLayout.EAST);


mainContainer.add(statusBar, BorderLayout.SOUTH);


add(mainContainer);

}


// Create modern header panel

private JPanel createHeaderPanel() {

JPanel header = new JPanel(new BorderLayout());

header.setBackground(PRIMARY_COLOR);

header.setBorder(new EmptyBorder(15, 25, 15, 25));


// Left side - Logo and title

JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));

leftPanel.setOpaque(false);


JLabel logoLabel = new JLabel(loadIcon("logo_ic.png", 32, 32));


JPanel titlePanel = new JPanel();

titlePanel.setOpaque(false);

titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));


JLabel titleLabel = new JLabel("RéservaSalle");

titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

titleLabel.setForeground(Color.WHITE);


JLabel subtitleLabel = new JLabel("Système de Gestion de Salles de Réunion");

subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

subtitleLabel.setForeground(new Color(255, 255, 255, 180));


titlePanel.add(titleLabel);

titlePanel.add(subtitleLabel);


leftPanel.add(logoLabel);

leftPanel.add(titlePanel);


// Right side - User info and logout

JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));

rightPanel.setOpaque(false);


JLabel userIcon = new JLabel(loadIcon("user_ic.png", 20, 20));


JLabel userLabel = new JLabel(currentUser.getPrenom() + " " + currentUser.getNom());

userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

userLabel.setForeground(Color.WHITE);


JLabel roleLabel = new JLabel("(" + currentUser.getRole() + ")");

roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

roleLabel.setForeground(WARNING_COLOR);


JButton logoutBtn = createStyledButton("Deconnexion", DANGER_COLOR, "logout_ic.png");

logoutBtn.addActionListener(e -> {

int confirm = showStyledConfirmDialog("Deconnexion",

"Êtes-vous sûr de vouloir vous déconnecter?",

DANGER_COLOR);

if (confirm == JOptionPane.YES_OPTION) {

dispose();

new ReservationDashboard().setVisible(true);

}

});


rightPanel.add(userIcon);

rightPanel.add(userLabel);

rightPanel.add(roleLabel);

rightPanel.add(Box.createHorizontalStrut(20));

rightPanel.add(logoutBtn);


header.add(leftPanel, BorderLayout.WEST);

header.add(rightPanel, BorderLayout.EAST);


return header;

}

// Auto-connect to notification server
private void autoConnectNotifications() {
    // Set up notification handler to show notifications when they arrive
    notificationClient.setNotificationHandler(notification -> {
        // Show notification as a toast/popup
        SwingUtilities.invokeLater(() -> {
            showNotificationToast(notification);
        });
    });
    
    // Set up connection status handler
    notificationClient.setConnectionStatusHandler(isConnected -> {
        SwingUtilities.invokeLater(() -> {
            System.out.println("[Notifications] Connection status changed: " + (isConnected ? "Connected" : "Disconnected"));
        });
    });
    
    // Try to auto-connect in background
    new Thread(() -> {
        try {
            Thread.sleep(1000); // Wait for UI to load
            if (notificationClient.connect()) {
                System.out.println("[Notifications] Auto-connected to notification server");
                // Silent success - no popup, just log
            } else {
                System.out.println("[Notifications] Socket server not available - notifications disabled");
            }
        } catch (Exception e) {
            System.err.println("[Notifications] Auto-connect failed: " + e.getMessage());
        }
    }).start();
}

// Show a notification toast popup
private void showNotificationToast(String message) {
    // Create a toast-style notification window
    JWindow toast = new JWindow();
    toast.setAlwaysOnTop(true);
    
    JPanel panel = new JPanel(new BorderLayout(10, 5));
    panel.setBackground(new Color(50, 50, 50));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(SUCCESS_COLOR, 2),
        BorderFactory.createEmptyBorder(15, 20, 15, 20)
    ));
    
    JLabel iconLabel = new JLabel("🔔");
    iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
    
    JLabel titleLabel = new JLabel("Nouvelle Notification");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    titleLabel.setForeground(Color.WHITE);
    
    JLabel messageLabel = new JLabel("<html><body style='width: 250px'>" + message + "</body></html>");
    messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    messageLabel.setForeground(new Color(200, 200, 200));
    
    JPanel textPanel = new JPanel();
    textPanel.setOpaque(false);
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    textPanel.add(titleLabel);
    textPanel.add(Box.createVerticalStrut(5));
    textPanel.add(messageLabel);
    
    panel.add(iconLabel, BorderLayout.WEST);
    panel.add(textPanel, BorderLayout.CENTER);
    
    toast.setContentPane(panel);
    toast.pack();
    
    // Position in bottom-right corner of screen
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    Insets scnMax = Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
    int x = screenSize.width - toast.getWidth() - 20;
    int y = screenSize.height - scnMax.bottom - toast.getHeight() - 20;
    toast.setLocation(x, y);
    
    toast.setVisible(true);
    
    // Auto-close after 5 seconds
    new Thread(() -> {
        try {
            Thread.sleep(5000);
            SwingUtilities.invokeLater(() -> {
                toast.dispose();
            });
        } catch (InterruptedException e) {
            // Ignore
        }
    }).start();
    
    // Also refresh data to show new reservations
    loadData();
}

// Create Dashboard panel (homepage with statistics)
private JPanel createDashboardPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(BACKGROUND_COLOR);
    panel.setBorder(new EmptyBorder(20, 20, 20, 20));
    
    // Header with welcome message
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    
    JPanel welcomePanel = new JPanel();
    welcomePanel.setOpaque(false);
    welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
    
    JLabel welcomeLabel = new JLabel("Bienvenue, " + currentUser.getPrenom() + " !");
    welcomeLabel.setFont(TITLE_FONT);
    welcomeLabel.setForeground(TEXT_PRIMARY);
    
    JLabel dateLabel = new JLabel(new java.text.SimpleDateFormat("EEEE dd MMMM yyyy", java.util.Locale.FRENCH).format(new java.util.Date()));
    dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    dateLabel.setForeground(TEXT_SECONDARY);
    
    welcomePanel.add(welcomeLabel);
    welcomePanel.add(dateLabel);
    
    JButton refreshBtn = createStyledButton("Actualiser", PRIMARY_COLOR, "refresh_ic.png");
    refreshBtn.addActionListener(e -> {
        loadData();
        // Refresh dashboard stats
        updateDashboardStats();
    });
    
    headerPanel.add(welcomePanel, BorderLayout.WEST);
    headerPanel.add(refreshBtn, BorderLayout.EAST);
    
    // Main content
    JPanel mainContent = new JPanel();
    mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
    mainContent.setBackground(BACKGROUND_COLOR);
    
    // Quick stats row
    JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
    statsRow.setOpaque(false);
    statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
    statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    int totalSalles = salleDAO.trouverToutes().size();
    int totalReservations = reservationDAO.trouverToutes().size();
    int myReservations = (int) reservationDAO.trouverParUtilisateur(currentUser.getId()).stream()
        .filter(r -> "CONFIRMEE".equals(r.getStatut())).count();
    long todayReservations = reservationDAO.trouverToutes().stream()
        .filter(r -> {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            return sdf.format(r.getDateReservation()).equals(sdf.format(new java.util.Date()));
        }).count();
    
    statsRow.add(createDashboardStatCard("Salles Disponibles", String.valueOf(totalSalles), PRIMARY_COLOR, "booking_ic.png"));
    statsRow.add(createDashboardStatCard("Mes Réservations", String.valueOf(myReservations), SUCCESS_COLOR, "calender_ic.png"));
    statsRow.add(createDashboardStatCard("Aujourd'hui", String.valueOf(todayReservations), WARNING_COLOR, "reserve_ic.png"));
    statsRow.add(createDashboardStatCard("Total Réservations", String.valueOf(totalReservations), SECONDARY_COLOR, "stats_ic.png"));
    
    mainContent.add(statsRow);
    mainContent.add(Box.createVerticalStrut(20));
    
    // Quick actions and recent activity
    JPanel contentRow = new JPanel(new GridLayout(1, 2, 15, 0));
    contentRow.setOpaque(false);
    contentRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
    contentRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    contentRow.add(createQuickActionsCard());
    contentRow.add(createRecentActivityCard());
    
    mainContent.add(contentRow);
    mainContent.add(Box.createVerticalGlue());
    
    // Scroll pane
    JScrollPane scrollPane = new JScrollPane(mainContent);
    scrollPane.setBorder(null);
    scrollPane.setBackground(BACKGROUND_COLOR);
    scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    
    return panel;
}

private JPanel createDashboardStatCard(String title, String value, Color color, String iconName) {
    JPanel card = new JPanel(new BorderLayout(10, 5));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(15, 15, 15, 15)
    ));
    
    JLabel iconLabel = new JLabel(loadIcon(iconName, 28, 28));
    
    JPanel textPanel = new JPanel();
    textPanel.setOpaque(false);
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    
    JLabel valueLabel = new JLabel(value);
    valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    valueLabel.setForeground(color);
    
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    titleLabel.setForeground(TEXT_SECONDARY);
    
    textPanel.add(valueLabel);
    textPanel.add(titleLabel);
    
    card.add(iconLabel, BorderLayout.WEST);
    card.add(textPanel, BorderLayout.CENTER);
    
    return card;
}

private JPanel createQuickActionsCard() {
    JPanel card = new JPanel(new BorderLayout(0, 15));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(15, 15, 15, 15)
    ));
    
    JLabel titleLabel = new JLabel("Actions Rapides");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    
    JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 0, 10));
    buttonsPanel.setOpaque(false);
    
    JButton newResBtn = createStyledButton("Nouvelle Réservation", SUCCESS_COLOR, "add_ic.png");
    newResBtn.addActionListener(e -> {
        tabbedPane.setSelectedIndex(2); // Go to reservations tab
        createNewReservation();
    });
    
    JButton viewSallesBtn = createStyledButton("Voir les Salles", PRIMARY_COLOR, "booking_ic.png");
    viewSallesBtn.addActionListener(e -> tabbedPane.setSelectedIndex(1));
    
    JButton viewResBtn = createStyledButton("Mes Réservations", SECONDARY_COLOR, "calender_ic.png");
    viewResBtn.addActionListener(e -> tabbedPane.setSelectedIndex(2));
    
    buttonsPanel.add(newResBtn);
    buttonsPanel.add(viewSallesBtn);
    buttonsPanel.add(viewResBtn);
    
    card.add(titleLabel, BorderLayout.NORTH);
    card.add(buttonsPanel, BorderLayout.CENTER);
    
    return card;
}

private JPanel createRecentActivityCard() {
    JPanel card = new JPanel(new BorderLayout(0, 10));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(15, 15, 15, 15)
    ));
    
    // Title with icon
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    titlePanel.setOpaque(false);
    titlePanel.add(new JLabel(loadIcon("activity_ic.png", 18, 18)));
    JLabel titleLabel = new JLabel("Activité Récente");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    titlePanel.add(titleLabel);
    
    JPanel activityList = new JPanel();
    activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
    activityList.setOpaque(false);
    
    // Get recent reservations for current user
    List<Reservation> myReservations = reservationDAO.trouverParUtilisateur(currentUser.getId());
    myReservations.sort((a, b) -> b.getDateReservation().compareTo(a.getDateReservation()));
    
    int count = 0;
    for (Reservation r : myReservations) {
        if (count >= 5) break;
        
        Salle salle = salleDAO.trouverParId(r.getSalleId());
        String salleName = salle != null ? salle.getNom() : "Salle " + r.getSalleId();
        
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(5, 0, 5, 0));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        Color statusColor = "CONFIRMEE".equals(r.getStatut()) ? SUCCESS_COLOR : 
                           "ANNULEE".equals(r.getStatut()) ? DANGER_COLOR : WARNING_COLOR;
        
        JLabel statusDot = new JLabel("●");
        statusDot.setForeground(statusColor);
        
        JLabel infoLabel = new JLabel(salleName + " - " + r.getDateReservation());
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel timeLabel = new JLabel(r.getHeureDebut() + " - " + r.getHeureFin());
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(TEXT_SECONDARY);
        
        item.add(statusDot, BorderLayout.WEST);
        item.add(infoLabel, BorderLayout.CENTER);
        item.add(timeLabel, BorderLayout.EAST);
        
        activityList.add(item);
        count++;
    }
    
    if (count == 0) {
        JLabel emptyLabel = new JLabel("Aucune réservation récente");
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        emptyLabel.setForeground(TEXT_SECONDARY);
        activityList.add(emptyLabel);
    }
    
    JScrollPane scrollPane = new JScrollPane(activityList);
    scrollPane.setBorder(null);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    
    card.add(titlePanel, BorderLayout.NORTH);
    card.add(scrollPane, BorderLayout.CENTER);
    
    return card;
}

private void updateDashboardStats() {
    // This will be called when refreshing - for now just reload data
    showStyledMessage("Actualisé", "Tableau de bord mis à jour", SUCCESS_COLOR);
}

// Create Settings panel (notifications + preferences)
private JPanel createSettingsPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(BACKGROUND_COLOR);
    panel.setBorder(new EmptyBorder(20, 20, 20, 20));
    
    // Header with icon
    JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    headerPanel.setOpaque(false);
    
    headerPanel.add(new JLabel(loadIcon("settings_ic.png", 24, 24)));
    JLabel titleLabel = new JLabel("Paramètres");
    titleLabel.setFont(TITLE_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    headerPanel.add(titleLabel);
    
    // Main content with sections
    JPanel mainContent = new JPanel();
    mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
    mainContent.setBackground(BACKGROUND_COLOR);
    
    // Notifications section
    mainContent.add(createNotificationSettingsCard());
    mainContent.add(Box.createVerticalStrut(15));
    
    // Profile section
    mainContent.add(createProfileSettingsCard());
    mainContent.add(Box.createVerticalStrut(15));
    
    // About section
    mainContent.add(createAboutCard());
    mainContent.add(Box.createVerticalGlue());
    
    // Scroll pane
    JScrollPane scrollPane = new JScrollPane(mainContent);
    scrollPane.setBorder(null);
    scrollPane.setBackground(BACKGROUND_COLOR);
    scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    
    return panel;
}

private JPanel createNotificationSettingsCard() {
    JPanel card = new JPanel(new BorderLayout(0, 15));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(20, 20, 20, 20)
    ));
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
    
    // Header with icon
    JPanel headerRow = new JPanel(new BorderLayout());
    headerRow.setOpaque(false);
    
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    titlePanel.setOpaque(false);
    titlePanel.add(new JLabel(loadIcon("notification_ic.png", 20, 20)));
    JLabel titleLabel = new JLabel("Notifications en Temps Réel");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    titlePanel.add(titleLabel);
    
    headerRow.add(titlePanel, BorderLayout.WEST);
    
    // Content
    JPanel content = new JPanel();
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setOpaque(false);
    
    // Auto-connect info
    JPanel autoConnectInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    autoConnectInfo.setOpaque(false);
    autoConnectInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
    JLabel infoIcon = new JLabel("💡");
    JLabel infoText = new JLabel("<html><i>Les abonnements se connectent automatiquement au serveur</i></html>");
    infoText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    infoText.setForeground(TEXT_SECONDARY);
    autoConnectInfo.add(infoIcon);
    autoConnectInfo.add(infoText);
    content.add(autoConnectInfo);
    content.add(Box.createVerticalStrut(15));
    
    // Room subscriptions with modern toggle switches
    JLabel subsLabel = new JLabel("Abonnements aux salles:");
    subsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    subsLabel.setForeground(TEXT_PRIMARY);
    subsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    content.add(subsLabel);
    content.add(Box.createVerticalStrut(10));
    
    JPanel roomsPanel = new JPanel(new GridLayout(0, 2, 15, 8));
    roomsPanel.setOpaque(false);
    roomsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    List<Salle> salles = salleDAO.trouverToutes();
    for (Salle salle : salles) {
        // Create modern mini toggle for each room
        JPanel roomTogglePanel = createMiniRoomToggle(salle);
        roomsPanel.add(roomTogglePanel);
    }
    
    content.add(roomsPanel);
    
    card.add(headerRow, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);
    
    return card;
}

// Create a mini room toggle for settings panel
private JPanel createMiniRoomToggle(Salle salle) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    panel.setOpaque(false);
    
    final int salleId = salle.getId();
    
    // Mini toggle switch
    JToggleButton toggle = new JToggleButton();
    toggle.setPreferredSize(new Dimension(40, 20));
    toggle.setFocusPainted(false);
    toggle.setBorderPainted(false);
    toggle.setContentAreaFilled(false);
    toggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
    
    // Load saved subscription state from database
    boolean isSubscribed = notificationSubscriptionDAO.isSubscribed(currentUser.getId(), salleId);
    toggle.setSelected(isSubscribed);
    
    toggle.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = c.getWidth();
            int height = c.getHeight();
            
            if (toggle.isSelected()) {
                g2.setColor(SUCCESS_COLOR);
            } else {
                g2.setColor(new Color(200, 200, 200));
            }
            g2.fillRoundRect(0, 2, width, height - 4, height - 4, height - 4);
            
            g2.setColor(Color.WHITE);
            int thumbX = toggle.isSelected() ? width - height + 3 : 3;
            g2.fillOval(thumbX, 4, height - 8, height - 8);
            
            g2.dispose();
        }
    });
    
    // Create label before action listener so it can be referenced
    JLabel label = new JLabel(salle.getNom());
    label.setFont(isSubscribed ? new Font("Segoe UI", Font.BOLD, 12) : new Font("Segoe UI", Font.PLAIN, 12));
    label.setForeground(isSubscribed ? SUCCESS_COLOR : TEXT_PRIMARY);
    
    toggle.addActionListener(e -> {
        // Auto-connect if not connected
        if (!notificationClient.isConnected()) {
            if (!notificationClient.connect()) {
                toggle.setSelected(false);
                showStyledMessage("Erreur de Connexion", 
                    "Le serveur de notifications n'est pas disponible.\nVérifiez que le serveur Socket est démarré.", 
                    DANGER_COLOR);
                return;
            }
        }
        
        if (toggle.isSelected()) {
            notificationClient.subscribeToRoom(salleId);
            // Save to database
            notificationSubscriptionDAO.subscribe(currentUser.getId(), salleId);
            label.setForeground(SUCCESS_COLOR);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        } else {
            notificationClient.unsubscribeFromRoom(salleId);
            // Remove from database
            notificationSubscriptionDAO.unsubscribe(currentUser.getId(), salleId);
            label.setForeground(TEXT_PRIMARY);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }
        toggle.repaint();
    });
    
    panel.add(toggle);
    panel.add(label);
    
    return panel;
}

private JPanel createProfileSettingsCard() {
    JPanel card = new JPanel(new BorderLayout(0, 15));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(20, 20, 20, 20)
    ));
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
    
    // Title with icon
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    titlePanel.setOpaque(false);
    titlePanel.add(new JLabel(loadIcon("user_ic.png", 20, 20)));
    JLabel titleLabel = new JLabel("Mon Profil");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    titlePanel.add(titleLabel);
    
    JPanel content = new JPanel(new GridLayout(3, 2, 15, 10));
    content.setOpaque(false);
    
    content.add(createInfoLabel("Nom:", currentUser.getNom() + " " + currentUser.getPrenom()));
    content.add(createInfoLabel("Email:", currentUser.getEmail()));
    content.add(createInfoLabel("Rôle:", currentUser.getRole()));
    content.add(createInfoLabel("ID:", String.valueOf(currentUser.getId())));
    
    JButton changePassBtn = createStyledButton("Changer mot de passe", WARNING_COLOR, "password_ic.png");
    changePassBtn.addActionListener(e -> showChangePasswordDialog());
    content.add(changePassBtn);
    
    card.add(titlePanel, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);
    
    return card;
}

private JPanel createInfoLabel(String label, String value) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    panel.setOpaque(false);
    
    JLabel labelL = new JLabel(label);
    labelL.setFont(new Font("Segoe UI", Font.BOLD, 12));
    labelL.setForeground(TEXT_SECONDARY);
    
    JLabel valueL = new JLabel(value);
    valueL.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    valueL.setForeground(TEXT_PRIMARY);
    
    panel.add(labelL);
    panel.add(valueL);
    return panel;
}

private JPanel createAboutCard() {
    JPanel card = new JPanel(new BorderLayout(0, 10));
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(20, 20, 20, 20)
    ));
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
    
    // Title with icon
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    titlePanel.setOpaque(false);
    titlePanel.add(new JLabel(loadIcon("info_ic.png", 20, 20)));
    JLabel titleLabel = new JLabel("À Propos");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    titlePanel.add(titleLabel);
    
    JPanel content = new JPanel();
    content.setOpaque(false);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    
    JLabel appName = new JLabel("RéservaSalle v1.0");
    appName.setFont(new Font("Segoe UI", Font.BOLD, 14));
    appName.setForeground(PRIMARY_COLOR);
    
    JLabel desc = new JLabel("<html>Système de réservation de salles de réunion<br>Distributed Systems Project - REST, SOAP, RMI, Socket</html>");
    desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    desc.setForeground(TEXT_SECONDARY);
    
    content.add(appName);
    content.add(Box.createVerticalStrut(5));
    content.add(desc);
    
    card.add(titlePanel, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);
    
    return card;
}

private void showChangePasswordDialog() {
    // Create styled dialog
    JDialog dialog = new JDialog(this, "Changer le mot de passe", true);
    dialog.setSize(420, 320);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(CARD_COLOR);
    
    // Header
    JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
    headerPanel.setBackground(PRIMARY_COLOR);
    JLabel headerIcon = new JLabel(loadIcon("password_ic.png", 24, 24));
    JLabel headerTitle = new JLabel("Changer le mot de passe");
    headerTitle.setFont(HEADER_FONT);
    headerTitle.setForeground(Color.WHITE);
    headerPanel.add(headerIcon);
    headerPanel.add(headerTitle);
    
    // Form panel
    JPanel formPanel = new JPanel();
    formPanel.setBackground(CARD_COLOR);
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBorder(new EmptyBorder(20, 25, 15, 25));
    
    // Current password
    JLabel currentLabel = new JLabel("Mot de passe actuel");
    currentLabel.setFont(BODY_FONT);
    currentLabel.setForeground(TEXT_SECONDARY);
    currentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    JPasswordField currentPass = new JPasswordField();
    currentPass.setFont(BODY_FONT);
    currentPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
    currentPass.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
        new EmptyBorder(8, 10, 8, 10)
    ));
    currentPass.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // New password
    JLabel newLabel = new JLabel("Nouveau mot de passe");
    newLabel.setFont(BODY_FONT);
    newLabel.setForeground(TEXT_SECONDARY);
    newLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    JPasswordField newPass = new JPasswordField();
    newPass.setFont(BODY_FONT);
    newPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
    newPass.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
        new EmptyBorder(8, 10, 8, 10)
    ));
    newPass.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // Confirm password
    JLabel confirmLabel = new JLabel("Confirmer le mot de passe");
    confirmLabel.setFont(BODY_FONT);
    confirmLabel.setForeground(TEXT_SECONDARY);
    confirmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    JPasswordField confirmPass = new JPasswordField();
    confirmPass.setFont(BODY_FONT);
    confirmPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
    confirmPass.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
        new EmptyBorder(8, 10, 8, 10)
    ));
    confirmPass.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    formPanel.add(currentLabel);
    formPanel.add(Box.createVerticalStrut(5));
    formPanel.add(currentPass);
    formPanel.add(Box.createVerticalStrut(15));
    formPanel.add(newLabel);
    formPanel.add(Box.createVerticalStrut(5));
    formPanel.add(newPass);
    formPanel.add(Box.createVerticalStrut(15));
    formPanel.add(confirmLabel);
    formPanel.add(Box.createVerticalStrut(5));
    formPanel.add(confirmPass);
    
    // Buttons panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
    buttonPanel.setBackground(CARD_COLOR);
    
    JButton saveBtn = createStyledButton("Enregistrer", SUCCESS_COLOR, "success_ic.png");
    saveBtn.setPreferredSize(new Dimension(130, 35));
    
    JButton cancelBtn = createStyledButton("Annuler", SECONDARY_COLOR, "cancel_ic.png");
    cancelBtn.setPreferredSize(new Dimension(130, 35));
    
    saveBtn.addActionListener(e -> {
        String current = new String(currentPass.getPassword());
        String newP = new String(newPass.getPassword());
        String confirm = new String(confirmPass.getPassword());
        
        if (current.isEmpty() || newP.isEmpty() || confirm.isEmpty()) {
            showStyledMessage("Erreur", "Veuillez remplir tous les champs", WARNING_COLOR);
            return;
        }
        if (!current.equals(currentUser.getMotDePasse())) {
            showStyledMessage("Erreur", "Mot de passe actuel incorrect", DANGER_COLOR);
            return;
        }
        if (!newP.equals(confirm)) {
            showStyledMessage("Erreur", "Les mots de passe ne correspondent pas", DANGER_COLOR);
            return;
        }
        if (newP.length() < 4) {
            showStyledMessage("Erreur", "Le mot de passe doit avoir au moins 4 caractères", DANGER_COLOR);
            return;
        }
        
        currentUser.setMotDePasse(newP);
        if (utilisateurDAO.mettreAJour(currentUser)) {
            showStyledMessage("Succès", "Mot de passe modifié avec succès", SUCCESS_COLOR);
            dialog.dispose();
        } else {
            showStyledMessage("Erreur", "Échec de la modification", DANGER_COLOR);
        }
    });
    
    cancelBtn.addActionListener(e -> dialog.dispose());
    
    buttonPanel.add(saveBtn);
    buttonPanel.add(cancelBtn);
    
    mainPanel.add(headerPanel, BorderLayout.NORTH);
    mainPanel.add(formPanel, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    dialog.setContentPane(mainPanel);
    dialog.setVisible(true);
}

// Create improved Services panel with better scrolling
private JPanel createServicesPanel() {
    ServiceMonitor monitor = new ServiceMonitor();
    return monitor;
}

// Create notifications panel with real-time socket connection
private JPanel createNotificationsPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(BACKGROUND_COLOR);
    panel.setBorder(new EmptyBorder(20, 20, 20, 20));
    
    // Header
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
    
    JLabel titleLabel = new JLabel("🔔 Centre de Notifications");
    titleLabel.setFont(TITLE_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    
    JLabel subtitleLabel = new JLabel("Recevez des mises à jour en temps réel via Socket TCP");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    subtitleLabel.setForeground(TEXT_SECONDARY);
    
    JPanel titleContent = new JPanel();
    titleContent.setOpaque(false);
    titleContent.setLayout(new BoxLayout(titleContent, BoxLayout.Y_AXIS));
    titleContent.add(titleLabel);
    titleContent.add(subtitleLabel);
    
    headerPanel.add(titleContent, BorderLayout.WEST);
    
    // Main content - two columns
    JPanel mainContent = new JPanel(new GridLayout(1, 2, 20, 0));
    mainContent.setOpaque(false);
    
    // Left column - Notification client panel
    JPanel notificationPanel = notificationClient.createNotificationPanel();
    
    // Right column - Subscription management
    JPanel subscriptionPanel = createSubscriptionPanel();
    
    mainContent.add(notificationPanel);
    mainContent.add(subscriptionPanel);
    
    // Info panel at bottom
    JPanel infoPanel = createNotificationInfoPanel();
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(mainContent, BorderLayout.CENTER);
    panel.add(infoPanel, BorderLayout.SOUTH);
    
    return panel;
}

// Create subscription management panel
private JPanel createSubscriptionPanel() {
    JPanel panel = new JPanel(new BorderLayout(0, 15));
    panel.setBackground(CARD_COLOR);
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(15, 15, 15, 15)
    ));
    
    // Header
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);
    JLabel headerLabel = new JLabel("📡 Abonnements aux Salles");
    headerLabel.setFont(HEADER_FONT);
    headerLabel.setForeground(SECONDARY_COLOR);
    
    // Auto-connect info badge
    JLabel autoConnectBadge = new JLabel("⚡ Auto-connexion activée");
    autoConnectBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
    autoConnectBadge.setForeground(SUCCESS_COLOR);
    autoConnectBadge.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(SUCCESS_COLOR, 1),
        BorderFactory.createEmptyBorder(3, 8, 3, 8)
    ));
    
    headerPanel.add(headerLabel, BorderLayout.WEST);
    headerPanel.add(autoConnectBadge, BorderLayout.EAST);
    
    // Room list with modern styled checkboxes
    JPanel roomListPanel = new JPanel();
    roomListPanel.setLayout(new BoxLayout(roomListPanel, BoxLayout.Y_AXIS));
    roomListPanel.setOpaque(false);
    
    List<Salle> salles = salleDAO.trouverToutes();
    for (Salle salle : salles) {
        // Create modern room subscription card
        JPanel roomCard = createRoomSubscriptionCard(salle);
        roomListPanel.add(roomCard);
        roomListPanel.add(Box.createVerticalStrut(8));
    }
    
    JScrollPane scrollPane = new JScrollPane(roomListPanel);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBackground(CARD_COLOR);
    scrollPane.getViewport().setBackground(CARD_COLOR);
    
    // Help text
    JPanel helpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    helpPanel.setOpaque(false);
    JLabel helpLabel = new JLabel("<html><i>💡 La connexion au serveur se fait automatiquement lors de la sélection d'une salle.</i></html>");
    helpLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    helpLabel.setForeground(TEXT_SECONDARY);
    helpPanel.add(helpLabel);
    
    panel.add(headerPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);
    panel.add(helpPanel, BorderLayout.SOUTH);
    
    return panel;
}

// Create a modern styled room subscription card
private JPanel createRoomSubscriptionCard(Salle salle) {
    JPanel card = new JPanel(new BorderLayout(10, 0));
    
    // Modern toggle switch
    final int salleId = salle.getId();
    
    // Load saved subscription state from database
    boolean isSubscribed = notificationSubscriptionDAO.isSubscribed(currentUser.getId(), salleId);
    
    // Set initial card appearance based on subscription state
    if (isSubscribed) {
        card.setBackground(new Color(232, 245, 233)); // Light green
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SUCCESS_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    } else {
        card.setBackground(new Color(248, 249, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    }
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
    
    // Room icon and info
    JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    leftPanel.setOpaque(false);
    
    JLabel roomIcon = new JLabel("🏢");
    roomIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
    
    JLabel roomLabel = new JLabel(salle.getNom());
    roomLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    roomLabel.setForeground(TEXT_PRIMARY);
    
    JLabel roomId = new JLabel("ID: " + salle.getId());
    roomId.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    roomId.setForeground(TEXT_SECONDARY);
    
    leftPanel.add(roomIcon);
    leftPanel.add(roomLabel);
    leftPanel.add(new JLabel(" • "));
    leftPanel.add(roomId);
    
    JToggleButton toggle = new JToggleButton();
    toggle.setSelected(isSubscribed); // Set initial state from database
    toggle.setPreferredSize(new Dimension(50, 26));
    toggle.setFocusPainted(false);
    toggle.setBorderPainted(false);
    toggle.setContentAreaFilled(false);
    toggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
    toggle.setToolTipText("Activer les notifications pour cette salle");
    
    // Custom painting for modern switch look
    toggle.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = c.getWidth();
            int height = c.getHeight();
            
            // Background track with gradient
            if (toggle.isSelected()) {
                GradientPaint gp = new GradientPaint(0, 0, SUCCESS_COLOR, width, 0, SUCCESS_COLOR.brighter());
                g2.setPaint(gp);
            } else {
                g2.setColor(new Color(180, 180, 180));
            }
            g2.fillRoundRect(0, 3, width, height - 6, height - 6, height - 6);
            
            // Circle thumb with shadow
            int thumbX = toggle.isSelected() ? width - height + 4 : 4;
            
            // Shadow
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillOval(thumbX + 1, 6, height - 10, height - 10);
            
            // Thumb
            g2.setColor(Color.WHITE);
            g2.fillOval(thumbX, 5, height - 10, height - 10);
            
            g2.dispose();
        }
    });
    
    toggle.addActionListener(e -> {
        // Auto-connect if not connected
        if (!notificationClient.isConnected()) {
            if (notificationClient.connect()) {
                // Don't show separate connection message, will show subscription message below
            } else {
                toggle.setSelected(false);
                showStyledMessage("Erreur de Connexion", 
                    "Le serveur de notifications n'est pas disponible.\nVérifiez que le serveur Socket (port 9999) est démarré.", 
                    DANGER_COLOR);
                return;
            }
        }
        
        if (toggle.isSelected()) {
            notificationClient.subscribeToRoom(salleId);
            // Save to database
            notificationSubscriptionDAO.subscribe(currentUser.getId(), salleId);
            card.setBackground(new Color(232, 245, 233)); // Light green
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SUCCESS_COLOR, 2),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            showStyledMessage("Notifications Activées", 
                "Vous recevrez des notifications en temps réel pour:\n" +
                salle.getNom() + "\n\n" +
                "Vous serez alerté lors de nouvelles réservations ou annulations.", 
                SUCCESS_COLOR);
        } else {
            notificationClient.unsubscribeFromRoom(salleId);
            // Remove from database
            notificationSubscriptionDAO.unsubscribe(currentUser.getId(), salleId);
            card.setBackground(new Color(248, 249, 250));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            showStyledMessage("Notifications Désactivées", 
                "Vous ne recevrez plus de notifications pour:\n" +
                salle.getNom(), 
                WARNING_COLOR);
        }
        toggle.repaint();
    });
    
    card.add(leftPanel, BorderLayout.CENTER);
    card.add(toggle, BorderLayout.EAST);
    
    // Hover effect
    card.addMouseListener(new MouseAdapter() {
        Color originalBg = card.getBackground();
        @Override
        public void mouseEntered(MouseEvent e) {
            if (!toggle.isSelected()) {
                card.setBackground(new Color(240, 240, 240));
            }
        }
        @Override
        public void mouseExited(MouseEvent e) {
            if (!toggle.isSelected()) {
                card.setBackground(new Color(248, 249, 250));
            }
        }
    });
    
    return card;
}

// Create info panel about socket connection
private JPanel createNotificationInfoPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(41, 128, 185, 20));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
        new EmptyBorder(12, 15, 12, 15)
    ));
    
    JLabel infoIcon = new JLabel("ℹ️");
    infoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
    
    JPanel textPanel = new JPanel();
    textPanel.setOpaque(false);
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    
    JLabel titleLabel = new JLabel("Système de Notifications Distribué");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    titleLabel.setForeground(PRIMARY_DARK);
    
    JLabel descLabel = new JLabel("<html>Ce système utilise une connexion <b>Socket TCP</b> sur le port <b>9999</b> " +
        "pour recevoir des notifications en temps réel. Les notifications incluent: " +
        "nouvelles réservations, annulations, et changements de disponibilité des salles.</html>");
    descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    descLabel.setForeground(SECONDARY_COLOR);
    
    textPanel.add(titleLabel);
    textPanel.add(Box.createVerticalStrut(3));
    textPanel.add(descLabel);
    
    panel.add(infoIcon, BorderLayout.WEST);
    panel.add(Box.createHorizontalStrut(10), BorderLayout.CENTER);
    panel.add(textPanel, BorderLayout.CENTER);
    
    return panel;
}


private JPanel createSallesPanel() {

JPanel panel = new JPanel(new BorderLayout(10, 10));

panel.setBackground(BACKGROUND_COLOR);

panel.setBorder(new EmptyBorder(15, 15, 15, 15));


// Top section with title and search
JPanel topSection = new JPanel(new BorderLayout(15, 0));
topSection.setOpaque(false);

JLabel titleLabel = new JLabel("Gestion des Salles de Réunion");
titleLabel.setFont(TITLE_FONT);
titleLabel.setForeground(TEXT_PRIMARY);

// Search panel
JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
searchPanel.setOpaque(false);
JLabel searchIcon = new JLabel(loadIcon("search_ic.png", 16, 16));
JTextField searchField = new JTextField(15);
searchField.setFont(BODY_FONT);
searchField.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
    new EmptyBorder(8, 10, 8, 10)
));
searchField.setToolTipText("Rechercher une salle...");
searchPanel.add(searchIcon);
searchPanel.add(searchField);

topSection.add(titleLabel, BorderLayout.WEST);
topSection.add(searchPanel, BorderLayout.EAST);


// Table with modern styling

String[] columns = {"ID", "Nom", "Type", "Capacité", "Équipements", "Disponible"};

sallesTableModel = new DefaultTableModel(columns, 0) {

@Override

public boolean isCellEditable(int row, int column) {

return false;

}

};

sallesTable = createStyledTable(sallesTableModel);

// Add search filter
TableRowSorter<DefaultTableModel> sallesSorter = new TableRowSorter<>(sallesTableModel);
sallesTable.setRowSorter(sallesSorter);
searchField.addKeyListener(new KeyAdapter() {
    @Override
    public void keyReleased(KeyEvent e) {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sallesSorter.setRowFilter(null);
        } else {
            sallesSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }
});

JScrollPane scrollPane = new JScrollPane(sallesTable);

scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));

scrollPane.getViewport().setBackground(Color.WHITE);


// Buttons panel with styled buttons

JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

buttonsPanel.setOpaque(false);


JButton refreshBtn = createStyledButton("Actualiser", PRIMARY_COLOR, "refresh_ic.png");

JButton reserveBtn = createStyledButton("Réserver", SUCCESS_COLOR, "reserve_ic.png");

JButton viewScheduleBtn = createStyledButton("Planning", PRIMARY_DARK, "calender_ic.png");


refreshBtn.addActionListener(e -> loadSalles());

reserveBtn.addActionListener(e -> reserverSalle());

viewScheduleBtn.addActionListener(e -> viewSalleSchedule());


buttonsPanel.add(refreshBtn);

buttonsPanel.add(reserveBtn);

buttonsPanel.add(viewScheduleBtn);


if ("ADMIN".equals(currentUser.getRole())) {

JButton addBtn = createStyledButton("Ajouter", SUCCESS_COLOR, "add_ic.png");

JButton editBtn = createStyledButton("Modifier", WARNING_COLOR, "edit_ic.png");

JButton deleteBtn = createStyledButton("Supprimer", DANGER_COLOR, "delete_ic.png");


addBtn.addActionListener(e -> addSalle());

editBtn.addActionListener(e -> editSalle());

deleteBtn.addActionListener(e -> deleteSalle());


buttonsPanel.add(Box.createHorizontalStrut(20));

buttonsPanel.add(addBtn);

buttonsPanel.add(editBtn);

buttonsPanel.add(deleteBtn);

}


// Add export button for all users
JButton exportSallesBtn = createStyledButton("Exporter", SECONDARY_COLOR, "export_ic.png");
exportSallesBtn.addActionListener(e -> exportTableToCSV(sallesTable, "salles"));
buttonsPanel.add(Box.createHorizontalStrut(20));
buttonsPanel.add(exportSallesBtn);


// Card panel for table

JPanel cardPanel = new JPanel(new BorderLayout());

cardPanel.setBackground(CARD_COLOR);

cardPanel.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(15, 15, 15, 15)

));

cardPanel.add(scrollPane, BorderLayout.CENTER);


JPanel topPanel = new JPanel(new BorderLayout());

topPanel.setOpaque(false);

topPanel.add(topSection, BorderLayout.NORTH);

topPanel.add(buttonsPanel, BorderLayout.SOUTH);


panel.add(topPanel, BorderLayout.NORTH);

panel.add(cardPanel, BorderLayout.CENTER);


return panel;

}


// Create mini stat badge for panels
private JPanel createMiniStat(String label, String value, Color color) {
    JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    badge.setOpaque(false);
    
    JLabel dot = new JLabel("●");
    dot.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    dot.setForeground(color);
    
    JLabel text = new JLabel(label + ": ");
    text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    text.setForeground(TEXT_SECONDARY);
    
    JLabel valueLabel = new JLabel(value);
    valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    valueLabel.setForeground(color);
    
    badge.add(dot);
    badge.add(text);
    badge.add(valueLabel);
    
    return badge;
}


// Create styled table with modern look

private JTable createStyledTable(DefaultTableModel model) {

JTable table = new JTable(model);

table.setFont(BODY_FONT);

table.setRowHeight(40);

table.setSelectionBackground(new Color(41, 128, 185, 80));

table.setSelectionForeground(Color.BLACK);

table.setGridColor(new Color(220, 220, 220));

table.setShowGrid(true);

table.setIntercellSpacing(new Dimension(1, 1));

table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

table.setFillsViewportHeight(true);

table.setForeground(Color.BLACK);

table.setBackground(Color.WHITE);


// Header styling with custom renderer for proper colors

JTableHeader header = table.getTableHeader();

header.setFont(new Font("Segoe UI", Font.BOLD, 13));

header.setPreferredSize(new Dimension(0, 45));

header.setReorderingAllowed(false);


// Custom header renderer for proper colors

DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {

@Override

public Component getTableCellRendererComponent(JTable table, Object value,

boolean isSelected, boolean hasFocus, int row, int column) {

JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

label.setBackground(SECONDARY_COLOR);

label.setForeground(Color.WHITE);

label.setFont(new Font("Segoe UI", Font.BOLD, 13));

label.setHorizontalAlignment(JLabel.CENTER);

label.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 1, PRIMARY_DARK));

label.setOpaque(true);

return label;

}

};

header.setDefaultRenderer(headerRenderer);


// Custom renderer for alternating rows with BLACK text

DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {

@Override

public Component getTableCellRendererComponent(JTable table, Object value,

boolean isSelected, boolean hasFocus, int row, int column) {

super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);


setHorizontalAlignment(JLabel.CENTER);

setFont(BODY_FONT);


if (isSelected) {

setBackground(new Color(41, 128, 185, 80));

setForeground(Color.BLACK);

} else {

setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));

setForeground(Color.BLACK);

}


return this;

}

};


// Apply renderer to all columns

for (int i = 0; i < table.getColumnCount(); i++) {

table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);

}


return table;

}


private JPanel createReservationsPanel() {

JPanel panel = new JPanel(new BorderLayout(10, 10));

panel.setBackground(BACKGROUND_COLOR);

panel.setBorder(new EmptyBorder(15, 15, 15, 15));


// Top section with title and search
JPanel topSection = new JPanel(new BorderLayout(15, 0));
topSection.setOpaque(false);

JLabel titleLabel = new JLabel("Gestion des Réservations");
titleLabel.setFont(TITLE_FONT);
titleLabel.setForeground(TEXT_PRIMARY);

// Search panel
JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
searchPanel.setOpaque(false);
JLabel searchIcon = new JLabel(loadIcon("search_ic.png", 16, 16));
JTextField searchField = new JTextField(15);
searchField.setFont(BODY_FONT);
searchField.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
    new EmptyBorder(8, 10, 8, 10)
));
searchField.setToolTipText("Rechercher une réservation...");
searchPanel.add(searchIcon);
searchPanel.add(searchField);

topSection.add(titleLabel, BorderLayout.WEST);
topSection.add(searchPanel, BorderLayout.EAST);


// Table with modern styling

String[] columns = {"ID", "Salle", "Date", "Début", "Fin", "Statut", "Description"};

reservationsTableModel = new DefaultTableModel(columns, 0) {

@Override

public boolean isCellEditable(int row, int column) {

return false;

}

};

reservationsTable = createStyledTable(reservationsTableModel);

// Add search filter
TableRowSorter<DefaultTableModel> reservationsSorter = new TableRowSorter<>(reservationsTableModel);
reservationsTable.setRowSorter(reservationsSorter);
searchField.addKeyListener(new KeyAdapter() {
    @Override
    public void keyReleased(KeyEvent e) {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            reservationsSorter.setRowFilter(null);
        } else {
            reservationsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }
});

JScrollPane scrollPane = new JScrollPane(reservationsTable);

scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));

scrollPane.getViewport().setBackground(Color.WHITE);


// Buttons panel with filter checkbox
JPanel buttonsPanel = new JPanel(new BorderLayout());
buttonsPanel.setOpaque(false);

JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
leftButtons.setOpaque(false);


JButton refreshBtn = createStyledButton("Actualiser", PRIMARY_COLOR, "refresh_ic.png");

JButton cancelBtn = createStyledButton("Annuler", DANGER_COLOR, "cancel_ic.png");

JButton newReservationBtn = createStyledButton("Nouvelle réservation", SUCCESS_COLOR, "add_ic.png");


refreshBtn.addActionListener(e -> loadReservations());

cancelBtn.addActionListener(e -> cancelReservation());

newReservationBtn.addActionListener(e -> createNewReservation());


leftButtons.add(refreshBtn);

leftButtons.add(cancelBtn);

leftButtons.add(newReservationBtn);

// Modern toggle switch for filtering user reservations
JPanel myReservationsToggle = createModernToggleSwitch("Mes réservations uniquement", false, (selected) -> {
    if (selected) {
        loadUserReservations();
    } else {
        loadReservations();
    }
});

JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
rightButtons.setOpaque(false);
rightButtons.add(myReservationsToggle);

// Add export button
JButton exportResBtn = createStyledButton("Exporter", SECONDARY_COLOR, "export_ic.png");
exportResBtn.addActionListener(e -> exportTableToCSV(reservationsTable, "reservations"));
rightButtons.add(exportResBtn);

buttonsPanel.add(leftButtons, BorderLayout.WEST);
buttonsPanel.add(rightButtons, BorderLayout.EAST);


// Card panel for table

JPanel cardPanel = new JPanel(new BorderLayout());

cardPanel.setBackground(CARD_COLOR);

cardPanel.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(15, 15, 15, 15)

));

cardPanel.add(scrollPane, BorderLayout.CENTER);


JPanel topPanel = new JPanel(new BorderLayout(0, 10));

topPanel.setOpaque(false);

topPanel.add(topSection, BorderLayout.NORTH);

topPanel.add(buttonsPanel, BorderLayout.SOUTH);


panel.add(topPanel, BorderLayout.NORTH);

panel.add(cardPanel, BorderLayout.CENTER);


return panel;

}


private JPanel createUsersPanel() {

JPanel panel = new JPanel(new BorderLayout(10, 15));

panel.setBackground(BACKGROUND_COLOR);

panel.setBorder(new EmptyBorder(15, 15, 15, 15));


// Title panel

JPanel titlePanel = new JPanel(new BorderLayout());

titlePanel.setOpaque(false);

JLabel titleLabel = new JLabel("Gestion des Utilisateurs");

titleLabel.setFont(TITLE_FONT);

titleLabel.setForeground(TEXT_PRIMARY);

titlePanel.add(titleLabel, BorderLayout.WEST);


// Table with modern styling

String[] columns = {"ID", "Nom", "Prénom", "Email", "Rôle"};

usersTableModel = new DefaultTableModel(columns, 0) {

@Override

public boolean isCellEditable(int row, int column) {

return false;

}

};

usersTable = createStyledTable(usersTableModel);

JScrollPane scrollPane = new JScrollPane(usersTable);

scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));

scrollPane.getViewport().setBackground(Color.WHITE);


// Buttons panel with styled buttons

JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

buttonsPanel.setOpaque(false);


JButton refreshBtn = createStyledButton("Actualiser", PRIMARY_COLOR, "refresh_ic.png");

JButton addBtn = createStyledButton("Ajouter utilisateur", SUCCESS_COLOR, "add-user_ic.png");

JButton editBtn = createStyledButton("Modifier", WARNING_COLOR, "user-edit_ic.png");

JButton deleteBtn = createStyledButton("Supprimer", DANGER_COLOR, "remove-user_ic.png");


refreshBtn.addActionListener(e -> loadUsers());

addBtn.addActionListener(e -> addUser());

editBtn.addActionListener(e -> editUser());

deleteBtn.addActionListener(e -> deleteUser());


buttonsPanel.add(refreshBtn);

buttonsPanel.add(addBtn);

buttonsPanel.add(editBtn);

buttonsPanel.add(deleteBtn);


// Add export button
JButton exportUsersBtn = createStyledButton("Exporter", SECONDARY_COLOR, "export_ic.png");
exportUsersBtn.addActionListener(e -> exportTableToCSV(usersTable, "utilisateurs"));
buttonsPanel.add(Box.createHorizontalStrut(20));
buttonsPanel.add(exportUsersBtn);


// Card panel for table

JPanel cardPanel = new JPanel(new BorderLayout());

cardPanel.setBackground(CARD_COLOR);

cardPanel.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(15, 15, 15, 15)

));

cardPanel.add(scrollPane, BorderLayout.CENTER);


JPanel topPanel = new JPanel(new BorderLayout());

topPanel.setOpaque(false);

topPanel.add(titlePanel, BorderLayout.NORTH);

topPanel.add(buttonsPanel, BorderLayout.SOUTH);


panel.add(topPanel, BorderLayout.NORTH);

panel.add(cardPanel, BorderLayout.CENTER);


return panel;

}


private void editUser() {

int selectedRow = usersTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner un utilisateur", WARNING_COLOR);

return;

}


int userId = (int) usersTableModel.getValueAt(selectedRow, 0);

Utilisateur user = utilisateurDAO.trouverParId(userId);


if (user == null) {

showStyledMessage("Erreur", "Utilisateur non trouvé", DANGER_COLOR);

return;

}


JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

panel.setBorder(new EmptyBorder(10, 10, 10, 10));


JTextField nomField = new JTextField(user.getNom());

JTextField prenomField = new JTextField(user.getPrenom());

JTextField emailField = new JTextField(user.getEmail());

JPasswordField passField = new JPasswordField();

JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});

roleCombo.setSelectedItem(user.getRole());


panel.add(new JLabel("Nom:"));

panel.add(nomField);

panel.add(new JLabel("Prénom:"));

panel.add(prenomField);

panel.add(new JLabel("Email:"));

panel.add(emailField);

panel.add(new JLabel("Nouveau mot de passe (laisser vide pour garder):"));

panel.add(passField);

panel.add(new JLabel("Rôle:"));

panel.add(roleCombo);


int result = JOptionPane.showConfirmDialog(this, panel, "Modifier utilisateur",

JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);


if (result == JOptionPane.OK_OPTION) {

user.setNom(nomField.getText());

user.setPrenom(prenomField.getText());

user.setEmail(emailField.getText());

String newPass = new String(passField.getPassword());

if (!newPass.isEmpty()) {

user.setMotDePasse(newPass);

}

user.setRole((String) roleCombo.getSelectedItem());


if (utilisateurDAO.mettreAJour(user)) {

showStyledMessage("Succes", "Utilisateur modifie avec succes!", SUCCESS_COLOR);

loadUsers();

} else {

showStyledMessage("Erreur", "Erreur lors de la modification", DANGER_COLOR);

}

}

}


private JPanel createAdminPanel() {

JPanel panel = new JPanel(new BorderLayout(15, 15));

panel.setBackground(BACKGROUND_COLOR);

panel.setBorder(new EmptyBorder(15, 15, 15, 15));


// Title panel with subtitle
JPanel titlePanel = new JPanel(new BorderLayout());
titlePanel.setOpaque(false);
JPanel titleContent = new JPanel();
titleContent.setOpaque(false);
titleContent.setLayout(new BoxLayout(titleContent, BoxLayout.Y_AXIS));

JLabel titleLabel = new JLabel("Panneau d'Administration");
titleLabel.setFont(TITLE_FONT);
titleLabel.setForeground(TEXT_PRIMARY);

JLabel subtitleLabel = new JLabel("Vue d'ensemble du système de réservation");
subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
subtitleLabel.setForeground(TEXT_SECONDARY);

titleContent.add(titleLabel);
titleContent.add(subtitleLabel);
titlePanel.add(titleContent, BorderLayout.WEST);


// Main content panel
JPanel mainContent = new JPanel();
mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
mainContent.setBackground(BACKGROUND_COLOR);

// Top stats row - 4 quick stat cards
JPanel quickStatsRow = new JPanel(new GridLayout(1, 4, 15, 0));
quickStatsRow.setOpaque(false);
quickStatsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
quickStatsRow.setPreferredSize(new Dimension(800, 100));

int totalSalles = salleDAO.trouverToutes().size();
int totalReservations = reservationDAO.trouverToutes().size();
int totalUsers = utilisateurDAO.trouverTous().size();
long activeReservations = reservationDAO.trouverToutes().stream()
    .filter(r -> "CONFIRMEE".equals(r.getStatut())).count();

quickStatsRow.add(createQuickStatCard("Salles", String.valueOf(totalSalles), PRIMARY_COLOR, "booking_ic.png"));
quickStatsRow.add(createQuickStatCard("Réservations", String.valueOf(totalReservations), SUCCESS_COLOR, "calender_ic.png"));
quickStatsRow.add(createQuickStatCard("Utilisateurs", String.valueOf(totalUsers), WARNING_COLOR, "users_ic.png"));
quickStatsRow.add(createQuickStatCard("Actives", String.valueOf(activeReservations), DANGER_COLOR, "reserve_ic.png"));

mainContent.add(quickStatsRow);
mainContent.add(Box.createVerticalStrut(15));


// Second row - detailed stats and actions
JPanel secondRow = new JPanel(new GridLayout(1, 2, 15, 0));
secondRow.setOpaque(false);
secondRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
secondRow.setPreferredSize(new Dimension(800, 250));


// Rooms by type card with visual bars
JPanel roomsCard = createRoomsByTypeCard();

// Actions card
JPanel actionsPanel = createModernActionCard();

secondRow.add(roomsCard);
secondRow.add(actionsPanel);

mainContent.add(secondRow);
mainContent.add(Box.createVerticalStrut(15));


// Third row - system info
JPanel thirdRow = new JPanel(new GridLayout(1, 1, 15, 0));
thirdRow.setOpaque(false);
thirdRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
thirdRow.setPreferredSize(new Dimension(800, 160));

JPanel infoPanel = createModernInfoCard();
thirdRow.add(infoPanel);

mainContent.add(thirdRow);
mainContent.add(Box.createVerticalGlue());

// Wrap in scroll pane
JScrollPane scrollPane = new JScrollPane(mainContent);
scrollPane.setBorder(null);
scrollPane.setBackground(BACKGROUND_COLOR);
scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
scrollPane.getVerticalScrollBar().setUnitIncrement(16);
scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

panel.add(titlePanel, BorderLayout.NORTH);

panel.add(scrollPane, BorderLayout.CENTER);


return panel;

}


// Quick stat card with icon and large number
private JPanel createQuickStatCard(String title, String value, Color accentColor, String iconName) {
    JPanel card = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw accent bar at top
            g2d.setColor(accentColor);
            g2d.fillRect(0, 0, getWidth(), 4);
        }
    };
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(15, 20, 15, 20)
    ));
    
    // Left side - icon
    JLabel iconLabel = new JLabel(loadIcon(iconName, 32, 32));
    iconLabel.setBorder(new EmptyBorder(5, 0, 0, 15));
    
    // Right side - text content
    JPanel textPanel = new JPanel();
    textPanel.setOpaque(false);
    textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
    
    JLabel valueLabel = new JLabel(value);
    valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
    valueLabel.setForeground(accentColor);
    
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    titleLabel.setForeground(TEXT_SECONDARY);
    
    textPanel.add(valueLabel);
    textPanel.add(titleLabel);
    
    card.add(iconLabel, BorderLayout.WEST);
    card.add(textPanel, BorderLayout.CENTER);
    
    return card;
}


// Rooms by type card with visual progress bars
private JPanel createRoomsByTypeCard() {
    JPanel card = new JPanel(new BorderLayout());
    card.setBackground(CARD_COLOR);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
        new EmptyBorder(20, 20, 20, 20)
    ));
    
    // Header
    JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    header.setOpaque(false);
    header.add(new JLabel(loadIcon("stats_ic.png", 20, 20)));
    JLabel titleLabel = new JLabel("Répartition des Salles");
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(TEXT_PRIMARY);
    header.add(titleLabel);
    
    // Accent bar
    JPanel accentBar = new JPanel();
    accentBar.setBackground(SUCCESS_COLOR);
    accentBar.setPreferredSize(new Dimension(0, 3));
    
    // Content with bars
    JPanel content = new JPanel();
    content.setOpaque(false);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBorder(new EmptyBorder(20, 5, 10, 5));
    
    int petites = salleDAO.trouverParType("PETITE").size();
    int moyennes = salleDAO.trouverParType("MOYENNE").size();
    int grandes = salleDAO.trouverParType("GRANDE").size();
    int total = petites + moyennes + grandes;
    
    content.add(createStatBarRow("Petites (2-4 pers.)", petites, total, new Color(52, 152, 219)));
    content.add(Box.createVerticalStrut(15));
    content.add(createStatBarRow("Moyennes (5-10 pers.)", moyennes, total, new Color(155, 89, 182)));
    content.add(Box.createVerticalStrut(15));
    content.add(createStatBarRow("Grandes (10+ pers.)", grandes, total, new Color(230, 126, 34)));
    
    JPanel topSection = new JPanel(new BorderLayout());
    topSection.setOpaque(false);
    topSection.add(header, BorderLayout.CENTER);
    topSection.add(accentBar, BorderLayout.SOUTH);
    
    card.add(topSection, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);
    
    return card;
}


// Create a stat bar row with label, progress bar, and value
private JPanel createStatBarRow(String label, int value, int total, Color barColor) {
    JPanel row = new JPanel(new BorderLayout(10, 5));
    row.setOpaque(false);
    
    // Top: label and value
    JPanel topRow = new JPanel(new BorderLayout());
    topRow.setOpaque(false);
    
    JLabel labelText = new JLabel(label);
    labelText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    labelText.setForeground(TEXT_SECONDARY);
    
    JLabel valueText = new JLabel(value + " salle" + (value > 1 ? "s" : ""));
    valueText.setFont(new Font("Segoe UI", Font.BOLD, 12));
    valueText.setForeground(TEXT_PRIMARY);
    
    topRow.add(labelText, BorderLayout.WEST);
    topRow.add(valueText, BorderLayout.EAST);
    
    // Bottom: progress bar
    int percentage = total > 0 ? (value * 100 / total) : 0;
    JProgressBar bar = new JProgressBar(0, 100);
    bar.setValue(percentage);
    bar.setStringPainted(false);
    bar.setForeground(barColor);
    bar.setBackground(new Color(240, 240, 240));
    bar.setBorderPainted(false);
    bar.setPreferredSize(new Dimension(0, 8));
    
    row.add(topRow, BorderLayout.NORTH);
    row.add(bar, BorderLayout.CENTER);
    
    return row;
}


private JPanel createModernStatCard(String icon, String title, Color accentColor, String[] labels, String[] values) {

JPanel card = new JPanel(new BorderLayout());

card.setBackground(CARD_COLOR);

card.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(20, 20, 20, 20)

));


// Header with icon and title

JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

header.setOpaque(false);


JLabel iconLabel = new JLabel(icon);

iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

iconLabel.setForeground(accentColor);


JLabel titleLabel = new JLabel(title);

titleLabel.setFont(HEADER_FONT);

titleLabel.setForeground(TEXT_PRIMARY);


header.add(iconLabel);

header.add(titleLabel);


// Accent bar

JPanel accentBar = new JPanel();

accentBar.setBackground(accentColor);

accentBar.setPreferredSize(new Dimension(0, 3));


// Content with stats

JPanel content = new JPanel();

content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

content.setOpaque(false);

content.setBorder(new EmptyBorder(15, 5, 0, 5));


for (int i = 0; i < labels.length; i++) {

JPanel row = new JPanel(new BorderLayout());

row.setOpaque(false);

row.setBorder(new EmptyBorder(8, 0, 8, 0));


JLabel labelText = new JLabel(labels[i]);

labelText.setFont(BODY_FONT);

labelText.setForeground(TEXT_SECONDARY);


JLabel valueText = new JLabel(values[i]);

valueText.setFont(new Font("Segoe UI", Font.BOLD, 18));

valueText.setForeground(accentColor);


row.add(labelText, BorderLayout.WEST);

row.add(valueText, BorderLayout.EAST);


content.add(row);


if (i < labels.length - 1) {

JSeparator sep = new JSeparator();

sep.setForeground(new Color(236, 240, 241));

content.add(sep);

}

}


JPanel topSection = new JPanel(new BorderLayout());

topSection.setOpaque(false);

topSection.add(header, BorderLayout.CENTER);

topSection.add(accentBar, BorderLayout.SOUTH);


card.add(topSection, BorderLayout.NORTH);

card.add(content, BorderLayout.CENTER);


return card;

}


private JPanel createModernActionCard() {

JPanel card = new JPanel(new BorderLayout());

card.setBackground(CARD_COLOR);

card.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(20, 20, 20, 20)

));


// Header

JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

header.setOpaque(false);


JLabel iconLabel = new JLabel(">");

iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

iconLabel.setForeground(WARNING_COLOR);


JLabel titleLabel = new JLabel("Actions Rapides");

titleLabel.setFont(HEADER_FONT);

titleLabel.setForeground(TEXT_PRIMARY);


header.add(iconLabel);

header.add(titleLabel);


// Accent bar

JPanel accentBar = new JPanel();

accentBar.setBackground(WARNING_COLOR);

accentBar.setPreferredSize(new Dimension(0, 3));


// Actions buttons

JPanel actionsContent = new JPanel();

actionsContent.setLayout(new BoxLayout(actionsContent, BoxLayout.Y_AXIS));

actionsContent.setOpaque(false);

actionsContent.setBorder(new EmptyBorder(20, 0, 0, 0));


JButton refreshDataBtn = createStyledButton("Rafraichir toutes les donnees", PRIMARY_COLOR, "refresh_ic.png");

refreshDataBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

refreshDataBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

refreshDataBtn.addActionListener(e -> {

loadData();

showStyledMessage("Succes", "Donnees actualisees!", SUCCESS_COLOR);

});


JButton exportBtn = createStyledButton("Exporter les statistiques", SUCCESS_COLOR, "stats_ic.png");

exportBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

exportBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

exportBtn.addActionListener(e -> exportStatistics());


JButton backupBtn = createStyledButton("Sauvegarder la base de donnees", SECONDARY_COLOR, "backup_ic.png");

backupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

backupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

backupBtn.addActionListener(e -> backupDatabase());


actionsContent.add(refreshDataBtn);

actionsContent.add(Box.createVerticalStrut(10));

actionsContent.add(exportBtn);

actionsContent.add(Box.createVerticalStrut(10));

actionsContent.add(backupBtn);


JPanel topSection = new JPanel(new BorderLayout());

topSection.setOpaque(false);

topSection.add(header, BorderLayout.CENTER);

topSection.add(accentBar, BorderLayout.SOUTH);


card.add(topSection, BorderLayout.NORTH);

card.add(actionsContent, BorderLayout.CENTER);


return card;

}


private JPanel createModernInfoCard() {

JPanel card = new JPanel(new BorderLayout());

card.setBackground(CARD_COLOR);

card.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(20, 20, 20, 20)

));


// Header

JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

header.setOpaque(false);


JLabel iconLabel = new JLabel("i");

iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

iconLabel.setForeground(DANGER_COLOR);


JLabel titleLabel = new JLabel("Services Système");

titleLabel.setFont(HEADER_FONT);

titleLabel.setForeground(TEXT_PRIMARY);


header.add(iconLabel);

header.add(titleLabel);


// Accent bar

JPanel accentBar = new JPanel();

accentBar.setBackground(DANGER_COLOR);

accentBar.setPreferredSize(new Dimension(0, 3));


// Info content

JPanel infoContent = new JPanel();

infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));

infoContent.setOpaque(false);

infoContent.setBorder(new EmptyBorder(15, 5, 0, 5));


String[][] services = {

{"REST API", "http://localhost:8080/api/"},

{"SOAP", "http://localhost:8081/reservation?wsdl"},

{"RMI", "localhost:1099"},

{"Socket", "localhost:9999"}

};


for (int i = 0; i < services.length; i++) {

JPanel row = new JPanel(new BorderLayout());

row.setOpaque(false);

row.setBorder(new EmptyBorder(6, 0, 6, 0));


JLabel serviceLabel = new JLabel(services[i][0]);

serviceLabel.setFont(BODY_FONT);

serviceLabel.setForeground(TEXT_PRIMARY);


JLabel urlLabel = new JLabel(services[i][1]);

urlLabel.setFont(new Font("Consolas", Font.PLAIN, 11));

urlLabel.setForeground(PRIMARY_COLOR);


row.add(serviceLabel, BorderLayout.WEST);

row.add(urlLabel, BorderLayout.EAST);


infoContent.add(row);


if (i < services.length - 1) {

JSeparator sep = new JSeparator();

sep.setForeground(new Color(236, 240, 241));

infoContent.add(sep);

}

}


JPanel topSection = new JPanel(new BorderLayout());

topSection.setOpaque(false);

topSection.add(header, BorderLayout.CENTER);

topSection.add(accentBar, BorderLayout.SOUTH);


card.add(topSection, BorderLayout.NORTH);

card.add(infoContent, BorderLayout.CENTER);


return card;

}


private JPanel createStatCard(String title, String content) {

JPanel panel = new JPanel(new BorderLayout());

panel.setBorder(BorderFactory.createTitledBorder(title));

JTextArea textArea = new JTextArea(content);

textArea.setEditable(false);

textArea.setBackground(panel.getBackground());

panel.add(textArea, BorderLayout.CENTER);

return panel;

}


// Data loading methods

private void loadData() {

loadSalles();

loadReservations();

if ("ADMIN".equals(currentUser.getRole())) {

loadUsers();

}

}


private void loadSalles() {

sallesTableModel.setRowCount(0);

List<Salle> salles = salleDAO.trouverToutes();

for (Salle s : salles) {

sallesTableModel.addRow(new Object[]{

s.getId(), s.getNom(), s.getType(), s.getCapacite(),

s.getEquipements(), s.isDisponible() ? "Oui" : "Non"

});

}

}


private void loadReservations() {

reservationsTableModel.setRowCount(0);

List<Reservation> reservations = reservationDAO.trouverToutes();

for (Reservation r : reservations) {

Salle salle = salleDAO.trouverParId(r.getSalleId());

reservationsTableModel.addRow(new Object[]{

r.getId(),

salle != null ? salle.getNom() : "N/A",

r.getDateReservation(),

r.getHeureDebut(),

r.getHeureFin(),

r.getStatut(),

r.getDescription()

});

}

}


private void loadUserReservations() {

reservationsTableModel.setRowCount(0);

List<Reservation> reservations = reservationDAO.trouverParUtilisateur(currentUser.getId());

for (Reservation r : reservations) {

Salle salle = salleDAO.trouverParId(r.getSalleId());

reservationsTableModel.addRow(new Object[]{

r.getId(),

salle != null ? salle.getNom() : "N/A",

r.getDateReservation(),

r.getHeureDebut(),

r.getHeureFin(),

r.getStatut(),

r.getDescription()

});

}

}


private void loadUsers() {

if (usersTableModel == null) return;

usersTableModel.setRowCount(0);

List<Utilisateur> users = utilisateurDAO.trouverTous();

for (Utilisateur u : users) {

usersTableModel.addRow(new Object[]{

u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole()

});

}

}


// Action methods

private void reserverSalle() {

int selectedRow = sallesTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner une salle", WARNING_COLOR);

return;

}


int salleId = (int) sallesTableModel.getValueAt(selectedRow, 0);

String salleName = (String) sallesTableModel.getValueAt(selectedRow, 1);


showReservationDialog(salleId, salleName);

}


private void createNewReservation() {

// Show styled room selection dialog
List<Salle> salles = salleDAO.trouverToutes();

if (salles.isEmpty()) {
    showStyledMessage("Information", "Aucune salle disponible", WARNING_COLOR);
    return;
}

// Create styled dialog
JDialog selectDialog = new JDialog(this, "Nouvelle réservation", true);
selectDialog.setSize(450, 350);
selectDialog.setLocationRelativeTo(this);
selectDialog.setResizable(false);

JPanel mainPanel = new JPanel(new BorderLayout());
mainPanel.setBackground(CARD_COLOR);

// Header
JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
headerPanel.setBackground(PRIMARY_COLOR);
headerPanel.add(new JLabel(loadIcon("reserve_ic.png", 24, 24)));
JLabel headerLabel = new JLabel("Choisir une salle");
headerLabel.setFont(HEADER_FONT);
headerLabel.setForeground(Color.WHITE);
headerPanel.add(headerLabel);

// Content panel
JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
contentPanel.setBackground(CARD_COLOR);
contentPanel.setBorder(new EmptyBorder(20, 25, 15, 25));

JLabel instructionLabel = new JLabel("Sélectionnez la salle à réserver:");
instructionLabel.setFont(BODY_FONT);
instructionLabel.setForeground(TEXT_PRIMARY);
instructionLabel.setIcon(loadIcon("booking_ic.png", 16, 16));

// Create styled list of rooms
DefaultListModel<String> listModel = new DefaultListModel<>();
for (Salle s : salles) {
    String item = s.getId() + " - " + s.getNom() + " (" + s.getType() + ", " + s.getCapacite() + " pers.)";
    listModel.addElement(item);
}

JList<String> salleList = new JList<>(listModel);
salleList.setFont(BODY_FONT);
salleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
salleList.setSelectedIndex(0);
salleList.setFixedCellHeight(35);
salleList.setSelectionBackground(PRIMARY_COLOR);
salleList.setSelectionForeground(Color.WHITE);
salleList.setBorder(new EmptyBorder(5, 10, 5, 10));

JScrollPane scrollPane = new JScrollPane(salleList);
scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
scrollPane.setPreferredSize(new Dimension(380, 150));

contentPanel.add(instructionLabel, BorderLayout.NORTH);
contentPanel.add(scrollPane, BorderLayout.CENTER);

// Button panel
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
buttonPanel.setBackground(CARD_COLOR);
buttonPanel.setBorder(new EmptyBorder(15, 0, 20, 0));

final int[] selectedSalleId = {-1};

JButton selectBtn = createStyledButton("Sélectionner", SUCCESS_COLOR, "reserve_ic.png");
selectBtn.setPreferredSize(new Dimension(140, 38));
selectBtn.addActionListener(e -> {
    if (salleList.getSelectedValue() != null) {
        String selected = salleList.getSelectedValue();
        selectedSalleId[0] = Integer.parseInt(selected.split(" - ")[0]);
        selectDialog.dispose();
    }
});

JButton cancelBtn = createStyledButton("Annuler", SECONDARY_COLOR, "cancel_ic.png");
cancelBtn.setPreferredSize(new Dimension(140, 38));
cancelBtn.addActionListener(e -> selectDialog.dispose());

// Double click to select
salleList.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            selectBtn.doClick();
        }
    }
});

buttonPanel.add(selectBtn);
buttonPanel.add(cancelBtn);

mainPanel.add(headerPanel, BorderLayout.NORTH);
mainPanel.add(contentPanel, BorderLayout.CENTER);
mainPanel.add(buttonPanel, BorderLayout.SOUTH);

selectDialog.setContentPane(mainPanel);
selectDialog.setVisible(true);

// After dialog closes, check if a room was selected
if (selectedSalleId[0] != -1) {
    Salle salle = salleDAO.trouverParId(selectedSalleId[0]);
    showReservationDialog(selectedSalleId[0], salle.getNom());
}

}


private void showReservationDialog(int salleId, String salleName) {

// Create modern styled dialog panel

JPanel mainPanel = new JPanel(new BorderLayout(10, 15));

mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

mainPanel.setBackground(CARD_COLOR);


// Header

JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

headerPanel.setBackground(PRIMARY_COLOR);

headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

headerPanel.add(new JLabel(loadIcon("calender_ic.png", 20, 20)));

JLabel headerLabel = new JLabel("Nouvelle Reservation - " + salleName);

headerLabel.setFont(HEADER_FONT);

headerLabel.setForeground(Color.WHITE);

headerPanel.add(headerLabel);


// Form panel

JPanel formPanel = new JPanel(new GridBagLayout());

formPanel.setOpaque(false);

GridBagConstraints gbc = new GridBagConstraints();

gbc.fill = GridBagConstraints.HORIZONTAL;

gbc.insets = new Insets(8, 5, 8, 5);


JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()), 15);

JTextField debutField = new JTextField("09:00", 15);

JTextField finField = new JTextField("10:00", 15);

JTextField descField = new JTextField(15);


// Style the text fields

JTextField[] fields = {dateField, debutField, finField, descField};

for (JTextField field : fields) {

field.setFont(BODY_FONT);

field.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

}


// Labels

String[] labelTexts = {"Salle:", "Date (yyyy-MM-dd):", "Heure debut (HH:mm):", "Heure fin (HH:mm):", "Description:"};

JLabel salleValueLabel = new JLabel(salleName);

salleValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

salleValueLabel.setForeground(PRIMARY_COLOR);


gbc.gridy = 0;

gbc.gridx = 0;

gbc.anchor = GridBagConstraints.WEST;

JLabel salleLabel = new JLabel(labelTexts[0]);

salleLabel.setFont(BODY_FONT);

formPanel.add(salleLabel, gbc);

gbc.gridx = 1;

formPanel.add(salleValueLabel, gbc);


gbc.gridy = 1;

gbc.gridx = 0;

JLabel dateLabel = new JLabel(labelTexts[1]);

dateLabel.setFont(BODY_FONT);

formPanel.add(dateLabel, gbc);

gbc.gridx = 1;

formPanel.add(dateField, gbc);


gbc.gridy = 2;

gbc.gridx = 0;

JLabel debutLabel = new JLabel(labelTexts[2]);

debutLabel.setFont(BODY_FONT);

formPanel.add(debutLabel, gbc);

gbc.gridx = 1;

formPanel.add(debutField, gbc);


gbc.gridy = 3;

gbc.gridx = 0;

JLabel finLabel = new JLabel(labelTexts[3]);

finLabel.setFont(BODY_FONT);

formPanel.add(finLabel, gbc);

gbc.gridx = 1;

formPanel.add(finField, gbc);


gbc.gridy = 4;

gbc.gridx = 0;

JLabel descLabel = new JLabel(labelTexts[4]);

descLabel.setFont(BODY_FONT);

formPanel.add(descLabel, gbc);

gbc.gridx = 1;

formPanel.add(descField, gbc);


mainPanel.add(headerPanel, BorderLayout.NORTH);

mainPanel.add(formPanel, BorderLayout.CENTER);


int result = JOptionPane.showConfirmDialog(this, mainPanel, "Nouvelle réservation",

JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);


if (result == JOptionPane.OK_OPTION) {

try {

Reservation reservation = new Reservation();

reservation.setSalleId(salleId);

reservation.setUtilisateurId(currentUser.getId());

reservation.setDateReservation(Date.valueOf(dateField.getText()));

reservation.setHeureDebut(Time.valueOf(debutField.getText() + ":00"));

reservation.setHeureFin(Time.valueOf(finField.getText() + ":00"));

reservation.setStatut("CONFIRMEE");

reservation.setDescription(descField.getText());


if (reservationDAO.hasConflict(reservation)) {

showStyledMessage("Erreur", "Conflit de réservation! Ce créneau n'est pas disponible.", DANGER_COLOR);

return;

}


if (reservationDAO.creer(reservation)) {

showStyledMessage("Succes", "Réservation créée avec succès!", SUCCESS_COLOR);

// Send notification to subscribed clients
NotificationSender.notifyNewReservation(
    reservation.getSalleId(),
    salleName,
    dateField.getText(),
    debutField.getText(),
    finField.getText()
);

loadReservations();

} else {

showStyledMessage("Erreur", "Erreur lors de la création", DANGER_COLOR);

}

} catch (Exception e) {

showStyledMessage("Erreur", "Erreur: " + e.getMessage(), DANGER_COLOR);

}

}

}


private void cancelReservation() {

int selectedRow = reservationsTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner une réservation", WARNING_COLOR);

return;

}


int resId = (int) reservationsTableModel.getValueAt(selectedRow, 0);

String status = (String) reservationsTableModel.getValueAt(selectedRow, 5);


if ("ANNULEE".equals(status)) {

showStyledMessage("Information", "Cette réservation est déjà annulée", PRIMARY_COLOR);

return;

}


int confirm = showStyledConfirmDialog("Confirmation",

"Êtes-vous sûr de vouloir annuler cette réservation?",

WARNING_COLOR);


if (confirm == JOptionPane.YES_OPTION) {

// Get reservation details before cancelling for notification
Reservation res = reservationDAO.trouverParId(resId);

if (reservationDAO.annuler(resId)) {

showStyledMessage("Succes", "Réservation annulée", SUCCESS_COLOR);

// Send notification about cancellation
if (res != null) {
    Salle salle = salleDAO.trouverParId(res.getSalleId());
    String salleName = salle != null ? salle.getNom() : "Salle " + res.getSalleId();
    NotificationSender.notifyCancelledReservation(
        res.getSalleId(),
        salleName,
        res.getDateReservation().toString(),
        res.getHeureDebut().toString().substring(0, 5),
        res.getHeureFin().toString().substring(0, 5)
    );
}

loadReservations();

} else {

showStyledMessage("Erreur", "Erreur lors de l'annulation", DANGER_COLOR);

}

}

}


private void viewSalleSchedule() {

int selectedRow = sallesTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner une salle", WARNING_COLOR);

return;

}


int salleId = (int) sallesTableModel.getValueAt(selectedRow, 0);

String salleName = (String) sallesTableModel.getValueAt(selectedRow, 1);


List<Reservation> reservations = reservationDAO.trouverParSalle(salleId);


// Create modern dialog

JPanel dialogPanel = new JPanel(new BorderLayout());

dialogPanel.setBackground(CARD_COLOR);


// Header

JPanel headerPanel = new JPanel(new BorderLayout());

headerPanel.setBackground(PRIMARY_COLOR);

headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));


JLabel headerLabel = new JLabel("Planning: " + salleName);

headerLabel.setFont(HEADER_FONT);

headerLabel.setForeground(Color.WHITE);

headerPanel.add(headerLabel, BorderLayout.WEST);


// Content

JPanel contentPanel = new JPanel();

contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

contentPanel.setBackground(CARD_COLOR);

contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));


if (reservations.isEmpty()) {

JLabel emptyLabel = new JLabel("Aucune reservation pour cette salle.");

emptyLabel.setFont(BODY_FONT);

emptyLabel.setForeground(TEXT_SECONDARY);

emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

contentPanel.add(emptyLabel);

} else {

for (Reservation r : reservations) {

if (!"ANNULEE".equals(r.getStatut())) {

JPanel resCard = new JPanel(new BorderLayout());

resCard.setBackground(new Color(248, 249, 250));

resCard.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(12, 15, 12, 15)

));

resCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

resCard.setAlignmentX(Component.LEFT_ALIGNMENT);


JPanel leftInfo = new JPanel();

leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));

leftInfo.setOpaque(false);


JLabel dateLabel = new JLabel("Date: " + r.getDateReservation().toString());

dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

dateLabel.setForeground(TEXT_PRIMARY);


JLabel timeLabel = new JLabel("Heure: " + r.getHeureDebut() + " - " + r.getHeureFin());

timeLabel.setFont(BODY_FONT);

timeLabel.setForeground(PRIMARY_COLOR);


leftInfo.add(dateLabel);

leftInfo.add(Box.createVerticalStrut(4));

leftInfo.add(timeLabel);


JLabel descLabel = new JLabel(r.getDescription() != null ? r.getDescription() : "");

descLabel.setFont(BODY_FONT);

descLabel.setForeground(TEXT_SECONDARY);


resCard.add(leftInfo, BorderLayout.WEST);

resCard.add(descLabel, BorderLayout.EAST);


contentPanel.add(resCard);

contentPanel.add(Box.createVerticalStrut(10));

}

}

}


JScrollPane scrollPane = new JScrollPane(contentPanel);

scrollPane.setBorder(null);

scrollPane.setPreferredSize(new Dimension(450, 350));

scrollPane.getViewport().setBackground(CARD_COLOR);


dialogPanel.add(headerPanel, BorderLayout.NORTH);

dialogPanel.add(scrollPane, BorderLayout.CENTER);


JOptionPane.showMessageDialog(this, dialogPanel, "Planning",

JOptionPane.PLAIN_MESSAGE);

}


private void addSalle() {

// Create modern styled dialog panel

JPanel mainPanel = new JPanel(new BorderLayout(10, 15));

mainPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

mainPanel.setBackground(CARD_COLOR);


// Header

JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

headerPanel.setBackground(SUCCESS_COLOR);

headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

JLabel headerLabel = new JLabel("Nouvelle Salle");

headerLabel.setFont(HEADER_FONT);

headerLabel.setForeground(Color.WHITE);

headerPanel.add(headerLabel);


// Form panel

JPanel formPanel = new JPanel(new GridBagLayout());

formPanel.setOpaque(false);

formPanel.setBorder(new EmptyBorder(15, 15, 5, 15));

GridBagConstraints gbc = new GridBagConstraints();

gbc.fill = GridBagConstraints.HORIZONTAL;

gbc.insets = new Insets(8, 5, 8, 5);


JTextField nomField = new JTextField(15);

JComboBox<String> typeCombo = new JComboBox<>(new String[]{"PETITE", "MOYENNE", "GRANDE"});

JSpinner capaciteSpinner = new JSpinner(new SpinnerNumberModel(6, 1, 100, 1));

JTextField equipField = new JTextField("tableau_blanc,projecteur", 15);


// Style the text fields

nomField.setFont(BODY_FONT);

nomField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

equipField.setFont(BODY_FONT);

equipField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

typeCombo.setFont(BODY_FONT);

capaciteSpinner.setFont(BODY_FONT);


// Labels

String[] labelTexts = {"Nom:", "Type:", "Capacite:", "Equipements:"};

JComponent[] inputs = {nomField, typeCombo, capaciteSpinner, equipField};


for (int i = 0; i < labelTexts.length; i++) {

gbc.gridy = i;

gbc.gridx = 0;

gbc.anchor = GridBagConstraints.WEST;

JLabel label = new JLabel(labelTexts[i]);

label.setFont(BODY_FONT);

formPanel.add(label, gbc);

gbc.gridx = 1;

formPanel.add(inputs[i], gbc);

}


mainPanel.add(headerPanel, BorderLayout.NORTH);

mainPanel.add(formPanel, BorderLayout.CENTER);


int result = JOptionPane.showConfirmDialog(this, mainPanel, "Nouvelle salle",

JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);


if (result == JOptionPane.OK_OPTION) {

Salle salle = new Salle();

salle.setNom(nomField.getText());

salle.setType((String) typeCombo.getSelectedItem());

salle.setCapacite((int) capaciteSpinner.getValue());

salle.setEquipements(equipField.getText());

salle.setDisponible(true);


if (salleDAO.creer(salle)) {

showStyledMessage("Succes", "Salle creee avec succes!", SUCCESS_COLOR);

loadSalles();

} else {

showStyledMessage("Erreur", "Erreur lors de la création", DANGER_COLOR);

}

}

}


private void editSalle() {

int selectedRow = sallesTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner une salle", WARNING_COLOR);

return;

}


int salleId = (int) sallesTableModel.getValueAt(selectedRow, 0);

Salle salle = salleDAO.trouverParId(salleId);


// Create modern styled dialog panel

JPanel mainPanel = new JPanel(new BorderLayout(10, 15));

mainPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

mainPanel.setBackground(CARD_COLOR);


// Header

JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

headerPanel.setBackground(WARNING_COLOR);

headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

JLabel headerLabel = new JLabel("Modifier Salle: " + salle.getNom());

headerLabel.setFont(HEADER_FONT);

headerLabel.setForeground(Color.WHITE);

headerPanel.add(headerLabel);


// Form panel

JPanel formPanel = new JPanel(new GridBagLayout());

formPanel.setOpaque(false);

formPanel.setBorder(new EmptyBorder(15, 15, 5, 15));

GridBagConstraints gbc = new GridBagConstraints();

gbc.fill = GridBagConstraints.HORIZONTAL;

gbc.insets = new Insets(8, 5, 8, 5);


JTextField nomField = new JTextField(salle.getNom(), 15);

JComboBox<String> typeCombo = new JComboBox<>(new String[]{"PETITE", "MOYENNE", "GRANDE"});

typeCombo.setSelectedItem(salle.getType());

JSpinner capaciteSpinner = new JSpinner(new SpinnerNumberModel(salle.getCapacite(), 1, 100, 1));

JTextField equipField = new JTextField(salle.getEquipements(), 15);

JCheckBox dispoCheck = new JCheckBox("Disponible", salle.isDisponible());

dispoCheck.setFont(BODY_FONT);

dispoCheck.setOpaque(false);


// Style the text fields

nomField.setFont(BODY_FONT);

nomField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

equipField.setFont(BODY_FONT);

equipField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

typeCombo.setFont(BODY_FONT);

capaciteSpinner.setFont(BODY_FONT);


// Labels

String[] labelTexts = {"Nom:", "Type:", "Capacite:", "Equipements:", "Statut:"};

JComponent[] inputs = {nomField, typeCombo, capaciteSpinner, equipField, dispoCheck};


for (int i = 0; i < labelTexts.length; i++) {

gbc.gridy = i;

gbc.gridx = 0;

gbc.anchor = GridBagConstraints.WEST;

JLabel label = new JLabel(labelTexts[i]);

label.setFont(BODY_FONT);

formPanel.add(label, gbc);

gbc.gridx = 1;

formPanel.add(inputs[i], gbc);

}


mainPanel.add(headerPanel, BorderLayout.NORTH);

mainPanel.add(formPanel, BorderLayout.CENTER);


int result = JOptionPane.showConfirmDialog(this, mainPanel, "Modifier salle",

JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);


if (result == JOptionPane.OK_OPTION) {

salle.setNom(nomField.getText());

salle.setType((String) typeCombo.getSelectedItem());

salle.setCapacite((int) capaciteSpinner.getValue());

salle.setEquipements(equipField.getText());

salle.setDisponible(dispoCheck.isSelected());


if (salleDAO.mettreAJour(salle)) {

showStyledMessage("Succes", "Salle modifiee avec succes!", SUCCESS_COLOR);

loadSalles();

} else {

showStyledMessage("Erreur", "Erreur lors de la modification", DANGER_COLOR);

}

}

}


private void deleteSalle() {

int selectedRow = sallesTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner une salle", WARNING_COLOR);

return;

}


int salleId = (int) sallesTableModel.getValueAt(selectedRow, 0);


int confirm = showStyledConfirmDialog("Confirmation",

"Êtes-vous sûr de vouloir supprimer cette salle?",

DANGER_COLOR);


if (confirm == JOptionPane.YES_OPTION) {

if (salleDAO.supprimer(salleId)) {

showStyledMessage("Succes", "Salle supprimée!", SUCCESS_COLOR);

loadSalles();

} else {

showStyledMessage("Erreur", "Erreur lors de la suppression", DANGER_COLOR);

}

}

}


private void addUser() {

// Create modern styled dialog panel

JPanel mainPanel = new JPanel(new BorderLayout(10, 15));

mainPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

mainPanel.setBackground(CARD_COLOR);


// Header

JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

headerPanel.setBackground(SUCCESS_COLOR);

headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
JLabel headerIcon = new JLabel(loadIcon("add-user_ic.png", 20, 20));
headerPanel.add(headerIcon);

JLabel headerLabel = new JLabel("Nouvel Utilisateur");

headerLabel.setFont(HEADER_FONT);

headerLabel.setForeground(Color.WHITE);

headerPanel.add(headerLabel);


// Form panel

JPanel formPanel = new JPanel(new GridBagLayout());

formPanel.setOpaque(false);

formPanel.setBorder(new EmptyBorder(15, 15, 5, 15));

GridBagConstraints gbc = new GridBagConstraints();

gbc.fill = GridBagConstraints.HORIZONTAL;

gbc.insets = new Insets(8, 5, 8, 5);


JTextField nomField = new JTextField(15);

JTextField prenomField = new JTextField(15);

JTextField emailField = new JTextField(15);

JPasswordField passField = new JPasswordField(15);

JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});


// Style the text fields

JTextField[] fields = {nomField, prenomField, emailField};

for (JTextField field : fields) {

field.setFont(BODY_FONT);

field.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

}

passField.setFont(BODY_FONT);

passField.setBorder(BorderFactory.createCompoundBorder(

BorderFactory.createLineBorder(new Color(189, 195, 199), 1),

new EmptyBorder(8, 10, 8, 10)

));

roleCombo.setFont(BODY_FONT);


// Password strength indicator
PasswordStrengthIndicator strengthIndicator = new PasswordStrengthIndicator();
passField.addKeyListener(new KeyAdapter() {
    @Override
    public void keyReleased(KeyEvent e) {
        strengthIndicator.updateStrength(new String(passField.getPassword()));
    }
});

// Show password button with icon
JButton showPassBtn = new JButton(loadIcon("show-password_.png", 16, 16));
showPassBtn.setPreferredSize(new Dimension(35, 30));
showPassBtn.setBackground(new Color(236, 240, 241));
showPassBtn.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
showPassBtn.setFocusPainted(false);
showPassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
showPassBtn.setToolTipText("Afficher/Masquer le mot de passe");
final boolean[] passVisible = {false};
showPassBtn.addActionListener(e -> {
    passVisible[0] = !passVisible[0];
    if (passVisible[0]) {
        passField.setEchoChar((char) 0);
    } else {
        passField.setEchoChar('•');
    }
});

// Password panel with show button and strength indicator
JPanel passPanel = new JPanel(new BorderLayout(3, 0));
passPanel.setOpaque(false);
JPanel passFieldPanel = new JPanel(new BorderLayout(3, 0));
passFieldPanel.setOpaque(false);
passFieldPanel.add(passField, BorderLayout.CENTER);
passFieldPanel.add(showPassBtn, BorderLayout.EAST);
passPanel.add(passFieldPanel, BorderLayout.CENTER);
passPanel.add(strengthIndicator, BorderLayout.SOUTH);


// Labels with icons
String[] labelTexts = {"Nom:", "Prenom:", "Email:", "Mot de passe:", "Role:"};
String[] labelIcons = {"user_ic.png", "user_ic.png", "email_ic.png", "password_ic.png", "settings_ic.png"};

JComponent[] inputs = {nomField, prenomField, emailField, passPanel, roleCombo};


for (int i = 0; i < labelTexts.length; i++) {

gbc.gridy = i;

gbc.gridx = 0;

gbc.anchor = GridBagConstraints.WEST;

JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
labelPanel.setOpaque(false);
labelPanel.add(new JLabel(loadIcon(labelIcons[i], 14, 14)));
JLabel label = new JLabel(labelTexts[i]);

label.setFont(BODY_FONT);

labelPanel.add(label);
formPanel.add(labelPanel, gbc);

gbc.gridx = 1;

formPanel.add(inputs[i], gbc);

}


mainPanel.add(headerPanel, BorderLayout.NORTH);

mainPanel.add(formPanel, BorderLayout.CENTER);


int result = JOptionPane.showConfirmDialog(this, mainPanel, "Nouvel utilisateur",

JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);


if (result == JOptionPane.OK_OPTION) {

Utilisateur user = new Utilisateur();

user.setNom(nomField.getText());

user.setPrenom(prenomField.getText());

user.setEmail(emailField.getText());

user.setMotDePasse(new String(passField.getPassword()));

user.setRole((String) roleCombo.getSelectedItem());


if (utilisateurDAO.creer(user)) {

showStyledMessage("Succes", "Utilisateur cree avec succes!", SUCCESS_COLOR);

loadUsers();

} else {

showStyledMessage("Erreur", "Erreur lors de la création", DANGER_COLOR);

}

}

}


private void deleteUser() {

int selectedRow = usersTable.getSelectedRow();

if (selectedRow < 0) {

showStyledMessage("Attention", "Veuillez sélectionner un utilisateur", WARNING_COLOR);

return;

}


int userId = (int) usersTableModel.getValueAt(selectedRow, 0);


if (userId == currentUser.getId()) {

showStyledMessage("Erreur", "Vous ne pouvez pas supprimer votre propre compte!", DANGER_COLOR);

return;

}


int confirm = showStyledConfirmDialog("Confirmation",

"Êtes-vous sûr de vouloir supprimer cet utilisateur?",

DANGER_COLOR);


if (confirm == JOptionPane.YES_OPTION) {

if (utilisateurDAO.supprimer(userId)) {

showStyledMessage("Succes", "Utilisateur supprimé!", SUCCESS_COLOR);

loadUsers();

} else {

showStyledMessage("Erreur", "Erreur lors de la suppression", DANGER_COLOR);

}

}

}


// ========== EXPORT AND BACKUP FUNCTIONALITY ==========


// Export statistics to CSV
private void exportStatistics() {
    JFileChooser fileChooser = createStyledFileChooser();
    fileChooser.setDialogTitle("Exporter les statistiques");
    fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
    fileChooser.setSelectedFile(new java.io.File("statistiques_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".csv"));
    
    int result = fileChooser.showSaveDialog(this);
    if (result == JFileChooser.APPROVE_OPTION) {
        java.io.File file = fileChooser.getSelectedFile();
        if (!file.getName().endsWith(".csv")) {
            file = new java.io.File(file.getAbsolutePath() + ".csv");
        }
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Write BOM for Excel compatibility
            writer.write('\ufeff');
            
            // Export Salles
            writer.println("=== SALLES DE REUNION ===");
            writer.println("ID,Nom,Type,Capacite,Equipements,Disponible");
            List<Salle> salles = salleDAO.trouverToutes();
            for (Salle salle : salles) {
                writer.printf("%d,\"%s\",\"%s\",%d,\"%s\",%s%n",
                    salle.getId(),
                    salle.getNom(),
                    salle.getType(),
                    salle.getCapacite(),
                    salle.getEquipements(),
                    salle.isDisponible() ? "Oui" : "Non");
            }
            
            writer.println();
            
            // Export Reservations
            writer.println("=== RESERVATIONS ===");
            writer.println("ID,Salle ID,Utilisateur ID,Date,Heure Debut,Heure Fin,Statut,Description");
            List<Reservation> reservations = reservationDAO.trouverToutes();
            for (Reservation res : reservations) {
                writer.printf("%d,%d,%d,%s,%s,%s,\"%s\",\"%s\"%n",
                    res.getId(),
                    res.getSalleId(),
                    res.getUtilisateurId(),
                    res.getDateReservation(),
                    res.getHeureDebut(),
                    res.getHeureFin(),
                    res.getStatut(),
                    res.getDescription() != null ? res.getDescription() : "");
            }
            
            writer.println();
            
            // Export Statistics Summary
            writer.println("=== STATISTIQUES ===");
            writer.println("Metrique,Valeur");
            writer.printf("Nombre total de salles,%d%n", salles.size());
            writer.printf("Nombre total de reservations,%d%n", reservations.size());
            
            long confirmedCount = reservations.stream().filter(r -> "CONFIRMEE".equals(r.getStatut())).count();
            long pendingCount = reservations.stream().filter(r -> "EN_ATTENTE".equals(r.getStatut())).count();
            long cancelledCount = reservations.stream().filter(r -> "ANNULEE".equals(r.getStatut())).count();
            
            writer.printf("Reservations confirmees,%d%n", confirmedCount);
            writer.printf("Reservations en attente,%d%n", pendingCount);
            writer.printf("Reservations annulees,%d%n", cancelledCount);
            writer.printf("Date d'export,%s%n", new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()));
            
            showStyledMessage("Export reussi!", 
                "Les statistiques ont ete exportees vers:\n" + file.getAbsolutePath(), 
                SUCCESS_COLOR);
                
        } catch (IOException e) {
            showStyledMessage("Erreur d'export", 
                "Impossible d'exporter les statistiques:\n" + e.getMessage(), 
                DANGER_COLOR);
        }
    }
}

// Export reservations for a specific table
private void exportTableToCSV(JTable table, String defaultFileName) {
    JFileChooser fileChooser = createStyledFileChooser();
    fileChooser.setDialogTitle("Exporter vers CSV");
    fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
    fileChooser.setSelectedFile(new java.io.File(defaultFileName + "_" + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()) + ".csv"));
    
    int result = fileChooser.showSaveDialog(this);
    if (result == JFileChooser.APPROVE_OPTION) {
        java.io.File file = fileChooser.getSelectedFile();
        if (!file.getName().endsWith(".csv")) {
            file = new java.io.File(file.getAbsolutePath() + ".csv");
        }
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\ufeff'); // BOM for Excel
            
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            
            // Write headers
            StringBuilder headerLine = new StringBuilder();
            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) headerLine.append(",");
                headerLine.append("\"").append(model.getColumnName(col)).append("\"");
            }
            writer.println(headerLine);
            
            // Write data
            for (int row = 0; row < model.getRowCount(); row++) {
                StringBuilder line = new StringBuilder();
                for (int col = 0; col < model.getColumnCount(); col++) {
                    if (col > 0) line.append(",");
                    Object value = model.getValueAt(row, col);
                    line.append("\"").append(value != null ? value.toString() : "").append("\"");
                }
                writer.println(line);
            }
            
            showStyledMessage("Export reussi!", 
                "Donnees exportees vers:\n" + file.getAbsolutePath(), 
                SUCCESS_COLOR);
                
        } catch (IOException e) {
            showStyledMessage("Erreur d'export", 
                "Impossible d'exporter:\n" + e.getMessage(), 
                DANGER_COLOR);
        }
    }
}

// Backup database to JSON file
private void backupDatabase() {
    JFileChooser fileChooser = createStyledFileChooser();
    fileChooser.setDialogTitle("Sauvegarder la base de donnees");
    fileChooser.setFileFilter(new FileNameExtensionFilter("JSON Files (*.json)", "json"));
    fileChooser.setSelectedFile(new java.io.File("backup_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".json"));
    
    int result = fileChooser.showSaveDialog(this);
    if (result == JFileChooser.APPROVE_OPTION) {
        java.io.File file = fileChooser.getSelectedFile();
        if (!file.getName().endsWith(".json")) {
            file = new java.io.File(file.getAbsolutePath() + ".json");
        }
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"backup_date\": \"").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date())).append("\",\n");
            
            // Salles
            json.append("  \"salles\": [\n");
            List<Salle> salles = salleDAO.trouverToutes();
            for (int i = 0; i < salles.size(); i++) {
                Salle s = salles.get(i);
                json.append("    {");
                json.append("\"id\":").append(s.getId()).append(",");
                json.append("\"nom\":\"").append(escapeJson(s.getNom())).append("\",");
                json.append("\"type\":\"").append(escapeJson(s.getType())).append("\",");
                json.append("\"capacite\":").append(s.getCapacite()).append(",");
                json.append("\"equipements\":\"").append(escapeJson(s.getEquipements())).append("\",");
                json.append("\"disponible\":").append(s.isDisponible());
                json.append("}").append(i < salles.size() - 1 ? "," : "").append("\n");
            }
            json.append("  ],\n");
            
            // Reservations
            json.append("  \"reservations\": [\n");
            List<Reservation> reservations = reservationDAO.trouverToutes();
            for (int i = 0; i < reservations.size(); i++) {
                Reservation r = reservations.get(i);
                json.append("    {");
                json.append("\"id\":").append(r.getId()).append(",");
                json.append("\"salleId\":").append(r.getSalleId()).append(",");
                json.append("\"utilisateurId\":").append(r.getUtilisateurId()).append(",");
                json.append("\"dateReservation\":\"").append(r.getDateReservation()).append("\",");
                json.append("\"heureDebut\":\"").append(r.getHeureDebut()).append("\",");
                json.append("\"heureFin\":\"").append(r.getHeureFin()).append("\",");
                json.append("\"statut\":\"").append(escapeJson(r.getStatut())).append("\",");
                json.append("\"description\":\"").append(escapeJson(r.getDescription() != null ? r.getDescription() : "")).append("\"");
                json.append("}").append(i < reservations.size() - 1 ? "," : "").append("\n");
            }
            json.append("  ],\n");
            
            // Utilisateurs (without passwords for security)
            json.append("  \"utilisateurs\": [\n");
            List<Utilisateur> utilisateurs = utilisateurDAO.trouverTous();
            for (int i = 0; i < utilisateurs.size(); i++) {
                Utilisateur u = utilisateurs.get(i);
                json.append("    {");
                json.append("\"id\":").append(u.getId()).append(",");
                json.append("\"nom\":\"").append(escapeJson(u.getNom())).append("\",");
                json.append("\"prenom\":\"").append(escapeJson(u.getPrenom())).append("\",");
                json.append("\"email\":\"").append(escapeJson(u.getEmail())).append("\",");
                json.append("\"role\":\"").append(escapeJson(u.getRole())).append("\"");
                json.append("}").append(i < utilisateurs.size() - 1 ? "," : "").append("\n");
            }
            json.append("  ]\n");
            
            json.append("}");
            
            writer.print(json.toString());
            
            showStyledMessage("Sauvegarde reussie!", 
                "Base de donnees sauvegardee vers:\n" + file.getAbsolutePath(), 
                SUCCESS_COLOR);
                
        } catch (IOException e) {
            showStyledMessage("Erreur de sauvegarde", 
                "Impossible de sauvegarder:\n" + e.getMessage(), 
                DANGER_COLOR);
        }
    }
}

// Helper to escape JSON strings
private String escapeJson(String text) {
    if (text == null) return "";
    return text.replace("\\", "\\\\")
               .replace("\"", "\\\"")
               .replace("\n", "\\n")
               .replace("\r", "\\r")
               .replace("\t", "\\t");
}

// Create a styled file chooser
private JFileChooser createStyledFileChooser() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setCurrentDirectory(new java.io.File(System.getProperty("user.home") + "/Documents"));
    return fileChooser;
}

// Show styled message dialog
private void showStyledMessage(String title, String message, Color accentColor) {
    JDialog dialog = new JDialog(this, title, true);
    dialog.setSize(450, 220);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(CARD_COLOR);
    
    // Determine icon based on color
    String iconName = "info_ic.png";
    if (accentColor.equals(SUCCESS_COLOR)) {
        iconName = "success_ic.png";
    } else if (accentColor.equals(DANGER_COLOR)) {
        iconName = "error_ic.png";
    } else if (accentColor.equals(WARNING_COLOR)) {
        iconName = "warning_ic.png";
    }
    
    // Header with accent color and icon
    JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
    headerPanel.setBackground(accentColor);
    
    JLabel iconLabel = new JLabel(loadIcon(iconName, 24, 24));
    headerPanel.add(iconLabel);
    
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(Color.WHITE);
    headerPanel.add(titleLabel);
    
    // Message content
    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBackground(CARD_COLOR);
    contentPanel.setBorder(new EmptyBorder(20, 25, 15, 25));
    
    JTextArea messageArea = new JTextArea(message);
    messageArea.setFont(BODY_FONT);
    messageArea.setForeground(TEXT_PRIMARY);
    messageArea.setBackground(CARD_COLOR);
    messageArea.setEditable(false);
    messageArea.setLineWrap(true);
    messageArea.setWrapStyleWord(true);
    contentPanel.add(messageArea, BorderLayout.CENTER);
    
    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.setBackground(CARD_COLOR);
    buttonPanel.setBorder(new EmptyBorder(10, 0, 15, 0));
    
    JButton okButton = createStyledButton("OK", accentColor);
    okButton.setPreferredSize(new Dimension(100, 35));
    okButton.addActionListener(e -> dialog.dispose());
    buttonPanel.add(okButton);
    
    mainPanel.add(headerPanel, BorderLayout.NORTH);
    mainPanel.add(contentPanel, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    dialog.setContentPane(mainPanel);
    dialog.setVisible(true);
}

// Show styled confirmation dialog
private int showStyledConfirmDialog(String title, String message, Color accentColor) {
    final int[] result = {JOptionPane.CANCEL_OPTION};
    
    JDialog dialog = new JDialog(this, title, true);
    dialog.setSize(450, 220);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(CARD_COLOR);
    
    // Determine icon based on color
    String iconName = "info_ic.png";
    if (accentColor.equals(SUCCESS_COLOR)) {
        iconName = "success_ic.png";
    } else if (accentColor.equals(DANGER_COLOR)) {
        iconName = "warning_ic.png";
    } else if (accentColor.equals(WARNING_COLOR)) {
        iconName = "warning_ic.png";
    }
    
    // Header with icon
    JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
    headerPanel.setBackground(accentColor);
    
    JLabel iconLabel = new JLabel(loadIcon(iconName, 24, 24));
    headerPanel.add(iconLabel);
    
    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(HEADER_FONT);
    titleLabel.setForeground(Color.WHITE);
    headerPanel.add(titleLabel);
    
    // Message
    JPanel contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBackground(CARD_COLOR);
    contentPanel.setBorder(new EmptyBorder(20, 25, 15, 25));
    
    JTextArea messageArea = new JTextArea(message);
    messageArea.setFont(BODY_FONT);
    messageArea.setForeground(TEXT_PRIMARY);
    messageArea.setBackground(CARD_COLOR);
    messageArea.setEditable(false);
    messageArea.setLineWrap(true);
    messageArea.setWrapStyleWord(true);
    contentPanel.add(messageArea, BorderLayout.CENTER);
    
    // Buttons
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
    buttonPanel.setBackground(CARD_COLOR);
    buttonPanel.setBorder(new EmptyBorder(10, 0, 15, 0));
    
    JButton yesButton = createStyledButton("Oui", SUCCESS_COLOR, "success_ic.png");
    yesButton.setPreferredSize(new Dimension(100, 35));
    yesButton.addActionListener(e -> {
        result[0] = JOptionPane.YES_OPTION;
        dialog.dispose();
    });
    
    JButton noButton = createStyledButton("Non", DANGER_COLOR, "cancel_ic.png");
    noButton.setPreferredSize(new Dimension(100, 35));
    noButton.addActionListener(e -> {
        result[0] = JOptionPane.NO_OPTION;
        dialog.dispose();
    });
    
    buttonPanel.add(yesButton);
    buttonPanel.add(noButton);
    
    mainPanel.add(headerPanel, BorderLayout.NORTH);
    mainPanel.add(contentPanel, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    dialog.setContentPane(mainPanel);
    dialog.setVisible(true);
    
    return result[0];
}


public static void main(String[] args) {

try {

// Set system look and feel for better appearance

UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());


// Set some global UI properties

UIManager.put("Button.arc", 10);

UIManager.put("Component.arc", 10);

UIManager.put("TextComponent.arc", 10);

} catch (Exception e) {

e.printStackTrace();

}


// Show splash screen then launch main app
SplashScreen.showSplash(() -> {
    new ReservationDashboard().setVisible(true);
});

}

} 