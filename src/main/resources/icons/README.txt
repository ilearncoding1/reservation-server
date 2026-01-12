==================================================
HOW TO USE CUSTOM ICONS
==================================================

Your icons are now implemented in the application!

ICON FILES IN THIS FOLDER:
--------------------------
- activity_ic.png      ✓ Used for Activité Récente card
- add_ic.png           ✓ Used for Ajouter buttons
- add-user_ic.png      ✓ Used for Ajouter utilisateur
- backup_ic.png        ✓ Used for Backup database button
- booking_ic.png       ✓ Used for Salles tab
- calender_ic.png      ✓ Used for Planning/Reservations tab
- cancel_ic.png        ✓ Used for Annuler button
- delete_ic.png        ✓ Used for Supprimer buttons
- download_ic.png      ✓ Available for use
- edit_ic.png          ✓ Used for Modifier buttons
- email_ic.png         ✓ Used for Email field labels
- error_ic.png         ✓ Used in error dialogs
- export_ic.png        ✓ Used for Exporter buttons
- info_ic.png          ✓ Used for À Propos card
- logout_ic.png        ✓ Used for Deconnexion button
- logo_ic.png          ✓ Used for app logo in header and login
- notification_ic.png  ✓ Used for Notifications settings card
- password_ic.png      ✓ Used for Password field labels
- refresh_ic.png       ✓ Used for Actualiser buttons
- remove-user_ic.png   ✓ Used for Supprimer utilisateur
- reserve_ic.png       ✓ Used for Reserver button
- search_ic.png        ✓ Used for search fields
- server_ic.png        ✓ Used for Services tab & all service cards
- settings_ic.png      ✓ Used for Paramètres tab header
- show-password_.png   ✓ Used for Show password checkbox
- stats_ic.png         ✓ Used for Tableau de Bord tab
- success_ic.png       ✓ Used in success dialogs & status bar
- user-edit_ic.png     ✓ Used for Modifier utilisateur
- user_ic.png          ✓ Used for Mon Profil card
- users_ic.png         ✓ Used for Utilisateurs tab
- warning_ic.png       ✓ Used in warning/confirm dialogs

USAGE IN CODE:
--------------
1. Button with icon:
   JButton btn = createStyledButton("Text", COLOR, "icon_ic.png");

2. Load icon for any component:
   ImageIcon icon = loadIcon("icon_ic.png", 20, 20);
   label.setIcon(icon);

3. Tab with icon:
   tabbedPane.addTab("Title", loadIcon("icon_ic.png", 20, 20), panel);

ICON SIZES USED:
----------------
- Buttons: 16x16 pixels
- Tabs: 20x20 pixels
- Status bar: 16x16 pixels
- Dialog headers: 24x24 pixels
- Login/Header logo: 32x32 to 64x64 pixels
- Form field labels: 14-16 pixels

==================================================