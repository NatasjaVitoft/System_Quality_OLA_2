package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Selvfølgelig en public klasse som kan bruges af hele applikationen
public class DBConnection {

    private static DBConnection instance; // Skal sikre singleton mønster og holder den eneste instans af DBConnection gennem applikationens levetid
    private Connection connection; // Selve forbindelsen til databasen


    // Oplysninger til at oprette forbindelse til databasen (burde nok ikke lige stå her rigtigt, men så vigtigt er det ikke lige nu)
    private static final String URL = "jdbc:mysql://localhost:3306/notes";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    // En privat constructor for at forhindre at man kan lave nye instanser udefra klassen
    // Der oprettes en forbindelse til databasen
    private DBConnection() {
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to the database", e);
        }
    }

    // En statisk metode til at hente instansen af DBConnection. Hvis instansen er null oprettes der en forbindelse til databasen, men ellers returneres den eksisterende instans bare. 
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // En metode til at hente selve forbindelsen til databasen, så den kan bruges i andre dele af applikationen
    public Connection getConnection() {
        return connection;
    }

    // Optional: reset singleton for tests
    public static void resetInstance() { instance = null; }
}
