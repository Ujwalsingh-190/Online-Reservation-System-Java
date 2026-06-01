package com.reservation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * DatabaseHelper handles all SQLite database operations.
 * It manages connection, table creation, user authentication, 
 * ticket booking, cancellation, and retrieval.
 */
public class DatabaseHelper {
    
    private static final String DB_URL;
    
    static {
        // Load the SQLite JDBC driver
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found. Make sure sqlite-jdbc JAR is in the classpath.");
            e.printStackTrace();
        }

        // Set up a dynamic path in the local User Home directory to avoid OneDrive cloud syncing and file locking!
        String userHome = System.getProperty("user.home");
        java.io.File dbFolder = new java.io.File(userHome, ".reservation_system");
        if (!dbFolder.exists()) {
            dbFolder.mkdirs(); // Automatically create the directory if it doesn't exist
        }
        java.io.File dbFile = new java.io.File(dbFolder, "reservation.db");
        
        // Ensure the file is writable by the system
        try {
            if (dbFile.exists()) {
                dbFile.setWritable(true);
            }
        } catch (Exception e) {
            System.err.println("Could not explicitly set writable: " + e.getMessage());
        }

        DB_URL = "jdbc:sqlite:" + dbFile.getAbsolutePath();
        System.out.println("Database configured at: " + dbFile.getAbsolutePath());
    }

    /**
     * Inner class representing a Reservation Ticket.
     * Makes it easy to pass booking data between database and GUI.
     */
    public static class Ticket {
        private final int pnr;
        private final String passengerName;
        private final String trainNumber;
        private final String trainName;
        private final String classType;
        private final String journeyDate;
        private final String fromLocation;
        private final String toLocation;
        private final String status;

        public Ticket(int pnr, String passengerName, String trainNumber, String trainName, 
                      String classType, String journeyDate, String fromLocation, String toLocation, String status) {
            this.pnr = pnr;
            this.passengerName = passengerName;
            this.trainNumber = trainNumber;
            this.trainName = trainName;
            this.classType = classType;
            this.journeyDate = journeyDate;
            this.fromLocation = fromLocation;
            this.toLocation = toLocation;
            this.status = status;
        }

        // Getters for displaying in the GUI and table
        public int getPnr() { return pnr; }
        public String getPassengerName() { return passengerName; }
        public String getTrainNumber() { return trainNumber; }
        public String getTrainName() { return trainName; }
        public String getClassType() { return classType; }
        public String getJourneyDate() { return journeyDate; }
        public String getFromLocation() { return fromLocation; }
        public String getToLocation() { return toLocation; }
        public String getStatus() { return status; }
    }

    /**
     * Gets a connection to the SQLite database.
     */
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Initializes the database. Creates necessary tables and seeds a default admin user if empty.
     */
    public static void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + " username TEXT PRIMARY KEY,"
                + " password TEXT NOT NULL"
                + ");";

        String createReservationsTable = "CREATE TABLE IF NOT EXISTS reservations ("
                + " pnr INTEGER PRIMARY KEY,"
                + " passenger_name TEXT NOT NULL,"
                + " train_number TEXT NOT NULL,"
                + " train_name TEXT NOT NULL,"
                + " class_type TEXT NOT NULL,"
                + " journey_date TEXT NOT NULL,"
                + " from_location TEXT NOT NULL,"
                + " to_location TEXT NOT NULL,"
                + " status TEXT NOT NULL DEFAULT 'BOOKED'"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create tables if they do not exist
            stmt.execute(createUsersTable);
            stmt.execute(createReservationsTable);
            
            // Seed a default admin user if users table is completely empty
            String checkUsers = "SELECT COUNT(*) FROM users";
            try (ResultSet rs = stmt.executeQuery(checkUsers)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String seedAdmin = "INSERT INTO users (username, password) VALUES ('admin', 'admin123')";
                    stmt.execute(seedAdmin);
                    System.out.println("Database initialized. Default admin user created (admin / admin123).");
                } else {
                    System.out.println("Database already exists and is initialized.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Validates if a user exists with the given username and password.
     */
    public static boolean validateLogin(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // Returns true if a match is found
            }
            
        } catch (SQLException e) {
            System.err.println("Error validating login: " + e.getMessage());
            return false;
        }
    }

    /**
     * Books a ticket by generating a unique 5-digit PNR and saving details to database.
     * @return The unique PNR number generated, or -1 if insertion failed.
     */
    public static int createReservation(String passengerName, String trainNumber, String trainName,
                                        String classType, String journeyDate, String fromLocation, String toLocation) {
        
        int pnr = generateUniquePNR();
        String query = "INSERT INTO reservations (pnr, passenger_name, train_number, train_name, "
                + "class_type, journey_date, from_location, to_location, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'BOOKED')";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, pnr);
            pstmt.setString(2, passengerName);
            pstmt.setString(3, trainNumber);
            pstmt.setString(4, trainName);
            pstmt.setString(5, classType);
            pstmt.setString(6, journeyDate);
            pstmt.setString(7, fromLocation);
            pstmt.setString(8, toLocation);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                return pnr;
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating reservation: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Retrieves ticket details for a given PNR number.
     * @return Ticket object if found, null otherwise.
     */
    public static Ticket getReservation(int pnr) {
        String query = "SELECT * FROM reservations WHERE pnr = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, pnr);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Ticket(
                        rs.getInt("pnr"),
                        rs.getString("passenger_name"),
                        rs.getString("train_number"),
                        rs.getString("train_name"),
                        rs.getString("class_type"),
                        rs.getString("journey_date"),
                        rs.getString("from_location"),
                        rs.getString("to_location"),
                        rs.getString("status")
                    );
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving reservation: " + e.getMessage());
        }
        return null;
    }

    /**
     * Cancels a ticket by changing its status to 'CANCELLED' in the database.
     * @return true if successfully cancelled, false otherwise.
     */
    public static boolean cancelReservation(int pnr) {
        String query = "UPDATE reservations SET status = 'CANCELLED' WHERE pnr = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, pnr);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error cancelling reservation: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all reservations from the database.
     */
    public static List<Ticket> getAllReservations() {
        List<Ticket> tickets = new ArrayList<>();
        String query = "SELECT * FROM reservations ORDER BY pnr DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                tickets.add(new Ticket(
                    rs.getInt("pnr"),
                    rs.getString("passenger_name"),
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("class_type"),
                    rs.getString("journey_date"),
                    rs.getString("from_location"),
                    rs.getString("to_location"),
                    rs.getString("status")
                ));
            }
            
        } catch (SQLException e) {
            System.err.println("Error listing reservations: " + e.getMessage());
        }
        return tickets;
    }

    /**
     * Generates a random unique 5-digit PNR.
     */
    private static int generateUniquePNR() {
        Random rand = new Random();
        int pnr;
        boolean exists = true;
        
        do {
            // Generate random number between 10000 and 99999
            pnr = 10000 + rand.nextInt(90000);
            
            // Verify uniqueness in database
            String checkQuery = "SELECT COUNT(*) FROM reservations WHERE pnr = ?";
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(checkQuery)) {
                
                pstmt.setInt(1, pnr);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        exists = false; // PNR is unique!
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error checking PNR uniqueness: " + e.getMessage());
                exists = false; // Break loop on error to avoid infinite loop
            }
        } while (exists);
        
        return pnr;
    }
}
