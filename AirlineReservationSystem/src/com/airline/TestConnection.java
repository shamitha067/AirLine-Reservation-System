package com.airline;

import java.sql.*;
import java.util.Scanner;

public class TestConnection {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("✅ Connected to database: " + conn.getCatalog());

            while (true) {
                System.out.println("\n--- Airline Reservation System ---");
                System.out.println("1. View All Flights");
                System.out.println("2. Search Flights by Origin and Destination");
                System.out.println("3. Book a Flight");
                System.out.println("4. View Reservation Details");
                System.out.println("5. Cancel Reservation");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> viewAllFlights(conn);
                    case 2 -> {
                        System.out.print("Enter Origin: ");
                        String origin = sc.nextLine();
                        System.out.print("Enter Destination: ");
                        String destination = sc.nextLine();
                        searchFlights(conn, origin, destination);
                    }
                    case 3 -> bookFlight(conn, sc);
                    case 4 -> viewReservations(conn);
                    case 5 -> cancelReservation(conn, sc);
                    case 6 -> {
                        System.out.println("👋 Exiting... Thank you for using the Airline System!");
                        return;
                    }
                    default -> System.out.println("❌ Invalid choice. Try again!");
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
        }

        sc.close();
    }

    // ✅ View all flights
    private static void viewAllFlights(Connection conn) throws SQLException {
        String sql = "SELECT * FROM flights";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Flight Details ---");
        while (rs.next()) {
            displayFlight(rs);
        }
        rs.close();
        stmt.close();
    }

    // ✅ Search flights
    private static void searchFlights(Connection conn, String origin, String destination) throws SQLException {
        String sql = "SELECT * FROM flights WHERE origin = ? AND destination = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, origin);
        pstmt.setString(2, destination);

        ResultSet rs = pstmt.executeQuery();

        boolean found = false;
        while (rs.next()) {
            displayFlight(rs);
            found = true;
        }

        if (!found) {
            System.out.println("⚠️ No flights found for this route.");
        }

        rs.close();
        pstmt.close();
    }

    // ✅ Book a flight
    private static void bookFlight(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Flight ID to book: ");
        String flightId = sc.nextLine();

        // Check if flight exists
        String checkSql = "SELECT * FROM flights WHERE flight_id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setString(1, flightId);
        ResultSet rs = checkStmt.executeQuery();

        if (!rs.next()) {
            System.out.println("⚠️ Invalid Flight ID!");
            rs.close();
            checkStmt.close();
            return;
        }

        System.out.print("Enter Passenger Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine(); // consume newline
        System.out.print("Enter Gender: ");
        String gender = sc.nextLine();
        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Number of Seats to Book: ");
        int seats = sc.nextInt();

        // Insert passenger
        String passengerSql = "INSERT INTO passengers (name, age, gender, phone, email) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(passengerSql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, gender);
        ps.setString(4, phone);
        ps.setString(5, email);
        ps.executeUpdate();

        ResultSet keys = ps.getGeneratedKeys();
        keys.next();
        int passengerId = keys.getInt(1);

        // Insert dummy payment
        String paymentSql = "INSERT INTO payments (mode, details, amount) VALUES (?, ?, ?)";
        PreparedStatement pay = conn.prepareStatement(paymentSql, Statement.RETURN_GENERATED_KEYS);
        pay.setString(1, "UPI");
        pay.setString(2, "user@upi");
        pay.setDouble(3, rs.getDouble("price") * seats);
        pay.executeUpdate();
        ResultSet payKeys = pay.getGeneratedKeys();
        payKeys.next();
        int paymentId = payKeys.getInt(1);

        // Insert reservation
        String resId = "RSV" + System.currentTimeMillis();
        String resSql = "INSERT INTO reservations (reservation_id, flight_id, passenger_id, payment_id, seats_booked, booked_at) VALUES (?, ?, ?, ?, ?, NOW())";
        PreparedStatement resStmt = conn.prepareStatement(resSql);
        resStmt.setString(1, resId);
        resStmt.setString(2, flightId);
        resStmt.setInt(3, passengerId);
        resStmt.setInt(4, paymentId);
        resStmt.setInt(5, seats);
        resStmt.executeUpdate();

        System.out.println("✅ Booking Successful! Reservation ID: " + resId);

        rs.close();
        checkStmt.close();
        ps.close();
        pay.close();
        resStmt.close();
    }

    // ✅ View reservations
    private static void viewReservations(Connection conn) throws SQLException {
        String sql = """
                SELECT r.reservation_id, f.flight_id, f.origin, f.destination, p.name, r.seats_booked, f.departure
                FROM reservations r
                JOIN flights f ON r.flight_id = f.flight_id
                JOIN passengers p ON r.passenger_id = p.passenger_id
                ORDER BY r.booked_at DESC
                """;

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Reservation Details ---");
        while (rs.next()) {
            System.out.println("Reservation ID: " + rs.getString("reservation_id"));
            System.out.println("Passenger: " + rs.getString("name"));
            System.out.println("Flight: " + rs.getString("flight_id") + " (" + rs.getString("origin") + " → " + rs.getString("destination") + ")");
            System.out.println("Seats: " + rs.getInt("seats_booked"));
            System.out.println("Departure: " + rs.getString("departure"));
            System.out.println("----------------------------------");
        }

        rs.close();
        stmt.close();
    }

    // ✅ Cancel reservation
    private static void cancelReservation(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Reservation ID to cancel: ");
        String resId = sc.nextLine();

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, resId);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Reservation cancelled successfully!");
        } else {
            System.out.println("⚠️ No reservation found with ID: " + resId);
        }

        ps.close();
    }

    // ✅ Display one flight
    private static void displayFlight(ResultSet rs) throws SQLException {
        System.out.println("Flight ID: " + rs.getString("flight_id"));
        System.out.println("From: " + rs.getString("origin") + " → To: " + rs.getString("destination"));
        System.out.println("Departure: " + rs.getString("departure"));
        System.out.println("Seats: " + rs.getInt("seats_available") + ", Price: ₹" + rs.getDouble("price"));
        System.out.println("----------------------------------");
    }
}
