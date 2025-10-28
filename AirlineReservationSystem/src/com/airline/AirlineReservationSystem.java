package com.airline;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AirlineReservationSystem {

    private static List<Flight> flights;
    private static List<Reservation> reservations;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Airline Reservation System (Console) ===");
        flights = DataStore.loadFlights();
        reservations = DataStore.loadReservations();

        seedSampleFlightsIfEmpty();

        boolean exit = false;
        while (!exit) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": listFlights(); break;
                case "2": searchFlights(); break;
                case "3": createBooking(); break;
                case "4": listReservations(); break;
                case "5": cancelReservation(); break;
                case "6": addFlight(); break;
                case "0": exit = true; break;
                default: System.out.println("Invalid choice.");
            }
        }

        // save before exiting
        DataStore.saveFlights(flights);
        DataStore.saveReservations(reservations);
        System.out.println("Saved data. Goodbye!");
    }

    private static void printMainMenu() {
        System.out.println("\nChoose an option:");
        System.out.println("1. List all flights");
        System.out.println("2. Search flights (origin/destination/date)");
        System.out.println("3. Book a flight");
        System.out.println("4. List reservations");
        System.out.println("5. Cancel reservation");
        System.out.println("6. Add a flight (admin)");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void listFlights() {
        System.out.println("\n--- Flights ---");
        if (flights.isEmpty()) { System.out.println("No flights available."); return; }
        for (Flight f : flights) {
            System.out.println(f);
        }
    }

    private static void searchFlights() {
        System.out.print("Origin (leave blank to skip): ");
        String origin = sc.nextLine().trim();
        System.out.print("Destination (leave blank to skip): ");
        String dest = sc.nextLine().trim();
        System.out.print("Date (yyyy-MM-dd, leave blank to skip): ");
        String date = sc.nextLine().trim();

        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        boolean found = false;
        for (Flight f : flights) {
            boolean ok = true;
            if (!origin.isEmpty() && !f.getOrigin().equalsIgnoreCase(origin)) ok = false;
            if (!dest.isEmpty() && !f.getDestination().equalsIgnoreCase(dest)) ok = false;
            if (!date.isEmpty()) {
                String depDate = f.getDeparture().format(df);
                if (!depDate.equals(date)) ok = false;
            }
            if (ok) {
                System.out.println(f);
                found = true;
            }
        }
        if (!found) System.out.println("No matching flights.");
    }

    private static void createBooking() {
        System.out.println("Enter Flight ID to book:");
        String fid = sc.nextLine().trim();
        Flight chosen = null;
        for (Flight f : flights) if (f.getFlightId().equalsIgnoreCase(fid)) chosen = f;
        if (chosen == null) { System.out.println("Flight not found."); return; }

        System.out.println("Flight chosen: " + chosen);

        System.out.print("Number of seats to book: ");
        int seats;
        try { seats = Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { System.out.println("Invalid number."); return; }

        if (seats <= 0 || seats > chosen.getSeatsAvailable()) {
            System.out.println("Requested seats not available.");
            return;
        }

        // passenger details
        System.out.print("Passenger name: ");
        String name = sc.nextLine().trim();
        System.out.print("Age: ");
        int age = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Gender: ");
        String gender = sc.nextLine().trim();
        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        Passenger p = new Passenger(name, age, gender, phone, email);

        double total = chosen.getPrice() * seats;
        System.out.println(String.format("Total amount: %.2f", total));
        System.out.println("Choose payment mode: 1.Cash  2.Card  3.UPI");
        String pm = sc.nextLine().trim();
        Payment.Mode mode = Payment.Mode.CASH;
        String details = "";
        if (pm.equals("2")) {
            mode = Payment.Mode.CARD;
            System.out.print("Enter last 4 digits of card: ");
            details = sc.nextLine().trim();
        } else if (pm.equals("3")) {
            mode = Payment.Mode.UPI;
            System.out.print("Enter UPI id (simulated): ");
            details = sc.nextLine().trim();
        } else {
            mode = Payment.Mode.CASH;
            details = "CASH";
        }
        Payment payment = new Payment(mode, details, total);

        // reserve seats and create reservation
        boolean reserved = chosen.reserveSeats(seats);
        if (!reserved) {
            System.out.println("Failed to reserve seats — concurrent change maybe.");
            return;
        }

        Reservation r = new Reservation(chosen, p, seats, payment);
        reservations.add(r);
        DataStore.saveFlights(flights);
        DataStore.saveReservations(reservations);

        System.out.println("Booking successful! Reservation details:");
        System.out.println(r);
    }

    private static void listReservations() {
        System.out.println("\n--- Reservations ---");
        if (reservations.isEmpty()) { System.out.println("No reservations."); return; }
        System.out.println("1. List all\n2. Search by passenger phone\n3. Search by reservation id");
        System.out.print("Choice: ");
        String c = sc.nextLine().trim();
        switch (c) {
            case "1":
                for (Reservation r : reservations) System.out.println(r + "\n---");
                break;
            case "2":
                System.out.print("Enter phone: ");
                String ph = sc.nextLine().trim();
                for (Reservation r : reservations) if (r.getPassenger().getPhone().equals(ph)) System.out.println(r + "\n---");
                break;
            case "3":
                System.out.print("Enter reservation id: ");
                String rid = sc.nextLine().trim();
                for (Reservation r : reservations) if (r.getReservationId().equalsIgnoreCase(rid)) System.out.println(r + "\n---");
                break;
            default:
                System.out.println("Invalid.");
        }
    }

    private static void cancelReservation() {
        System.out.print("Enter reservation id to cancel: ");
        String rid = sc.nextLine().trim();
        Reservation target = null;
        for (Reservation r : reservations) if (r.getReservationId().equalsIgnoreCase(rid)) { target = r; break; }
        if (target == null) { System.out.println("Reservation not found."); return; }
        reservations.remove(target);
        // release seats
        target.getFlight().releaseSeats(target.getSeatsBooked());
        // simple refund logic (we won't implement money transfer, only simulate)
        System.out.println("Reservation cancelled. Refund (simulated) amount: " + target.getPayment().getAmount());
        DataStore.saveFlights(flights);
        DataStore.saveReservations(reservations);
    }

    private static void addFlight() {
        System.out.print("Flight id: ");
        String fid = sc.nextLine().trim();
        System.out.print("Origin: ");
        String o = sc.nextLine().trim();
        System.out.print("Destination: ");
        String d = sc.nextLine().trim();
        System.out.print("Departure (yyyy-MM-dd HH:mm): ");
        String dep = sc.nextLine().trim();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime dt;
        try { dt = LocalDateTime.parse(dep, f); } catch (Exception e) { System.out.println("Bad datetime format."); return; }
        System.out.print("Seats: ");
        int seats = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Price: ");
        double price = Double.parseDouble(sc.nextLine().trim());

        Flight fl = new Flight(fid, o, d, dt, seats, price);
        flights.add(fl);
        DataStore.saveFlights(flights);
        System.out.println("Flight added.");
    }

    private static void seedSampleFlightsIfEmpty() {
        if (!flights.isEmpty()) return;
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        flights.add(new Flight("AI101", "Chennai", "Bengaluru", LocalDateTime.parse("2025-10-10 09:00", f), 10, 2500.0));
        flights.add(new Flight("AI102", "Bengaluru", "Mumbai", LocalDateTime.parse("2025-10-11 14:30", f), 15, 3500.0));
        flights.add(new Flight("AI103", "Chennai", "Delhi", LocalDateTime.parse("2025-10-12 20:00", f), 8, 5500.0));
        DataStore.saveFlights(flights);
    }
}
