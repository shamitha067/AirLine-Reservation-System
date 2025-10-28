package com.airline;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataStore {

    // -------------------- FILE STORAGE SECTION --------------------
    private static final String FLIGHT_FILE = "flights.dat";
    private static final String RES_FILE = "reservations.dat";

    @SuppressWarnings("unchecked")
    public static List<Flight> loadFlights() {
        File f = new File(FLIGHT_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Flight>) ois.readObject();
        } catch (Exception e) {
            System.out.println("⚠️ Failed to load flights: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveFlights(List<Flight> flights) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FLIGHT_FILE))) {
            oos.writeObject(flights);
        } catch (Exception e) {
            System.out.println("⚠️ Failed to save flights: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Reservation> loadReservations() {
        File f = new File(RES_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Reservation>) ois.readObject();
        } catch (Exception e) {
            System.out.println("⚠️ Failed to load reservations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveReservations(List<Reservation> reservations) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RES_FILE))) {
            oos.writeObject(reservations);
        } catch (Exception e) {
            System.out.println("⚠️ Failed to save reservations: " + e.getMessage());
        }
    }


    // -------------------- DATABASE CONNECTION SECTION --------------------
    private static final String URL = "jdbc:mysql://localhost:3306/airline_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Shamitha@1009";

    /**
     * Establishes and returns a connection to the MySQL database.
     * @return Connection object to airline_db
     * @throws SQLException if a connection error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Quick test method for verifying database connectivity.
     */
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Connected to database: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }
    }
}
