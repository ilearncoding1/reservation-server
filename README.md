# 🏢 RéservaSalle - Système de Réservation de Salles de Réunion

A modern Java Swing desktop application for managing meeting room reservations with a beautiful custom UI.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Swing](https://img.shields.io/badge/GUI-Swing-blue)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)

## 📋 Description

Ce projet implémente un système de réservation de salles de réunion distribué permettant aux utilisateurs de réserver, modifier ou consulter les disponibilités des salles de manière centralisée et en temps réel.

## ✨ Features

### 🔐 Authentication
- Secure login with email/password
- Show/hide password toggle with custom icon
- Role-based access (Admin/User)

### 📅 Reservation Management
- Create, view, and cancel room reservations
- Visual room selection dialog
- Conflict detection for overlapping reservations
- Filter reservations by user

### 🏠 Room Management (Admin)
- Add, edit, and delete meeting rooms
- Room types: PETITE, MOYENNE, GRANDE
- Equipment tracking (projector, whiteboard, etc.)
- Availability status

### 👥 User Management (Admin)
- Create and manage user accounts
- Assign roles (Admin/User)
- Secure password handling

### 📊 Export & Backup
- Export statistics to CSV
- Export any table to CSV
- Full database backup to JSON

### 🎨 Modern UI
- 25+ custom icons throughout the application
- Styled buttons with hover effects
- Modern color scheme
- Styled message dialogs and confirmations
- Responsive table headers

## 🛠️ Technologies Utilisées

| Technology | Purpose |
|------------|---------|
| Java 17+ | Programming Language |
| Swing | GUI Framework |
| MySQL | Database |
| JDBC | Database Connectivity |
| Maven | Build Tool |
| JAX-WS (SOAP) | Web Services |
| JAX-RS (REST) | REST API |
| RMI | Remote Method Invocation |
| Sockets TCP | Real-time notifications |

## 📁 Project Structure

```
com.reservation/
├── model/                    # Entités (Salle, Reservation, Utilisateur)
├── dao/                      # Data Access Objects
├── rest/                     # Services REST (JAX-RS)
├── soap/                     # Services SOAP (JAX-WS)
├── rmi/                      # Services RMI
├── socket/                   # Serveur/Client Socket TCP
├── gui/                      # Interface graphique Swing
├── util/                     # Utilitaires (DBConnection)
└── MainServer.java           # Lanceur principal
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- MySQL Server
- Maven

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/reservation-server.git
   cd reservation-server
   ```

2. **Set up the database**
   ```bash
   mysql -u root -p < src/main/resources/database.sql
   ```

3. **Configure database connection**
   
   Update `DBConnection.java` with your MySQL credentials.

4. **Build the project**
   ```bash
   mvn clean install
   ```

5. **Run the GUI application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.reservation.gui.ReservationDashboard"
   ```

### Types de Salles

| Type    | Capacité   | Équipements |
|---------|------------|-------------|
| PETITE  | 4-6 pers.  | Tableau blanc, projecteur |
| MOYENNE | 6-12 pers. | Tableau blanc, projecteur, vidéoconférence |
| GRANDE  | 12-25 pers.| Tous équipements + microphones, écran |

## 🎨 Custom Icons

The application uses 25+ custom icons for a modern look:
- Navigation icons (tabs, buttons)
- Action icons (add, edit, delete, export)
- Status icons (success, error, warning)
- Form icons (email, password, user)

## 📸 Screenshots

*Coming soon*

## 👤 Author

**ilearncoding1**

## 📝 License

This project is open source and available under the MIT License.

---

⭐ Star this repository if you find it helpful!