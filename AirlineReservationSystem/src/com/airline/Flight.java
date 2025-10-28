package com.airline;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Flight implements Serializable {
    private static final long serialVersionUID = 1L;
    private String flightId;
    private String origin;
    private String destination;
    private LocalDateTime departure;
    private int seatsAvailable;
    private double price;

    public Flight(String flightId, String origin, String destination, LocalDateTime departure, int seatsAvailable, double price) {
        this.flightId = flightId;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.seatsAvailable = seatsAvailable;
        this.price = price;
    }

    public String getFlightId() { return flightId; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDeparture() { return departure; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public double getPrice() { return price; }

    public boolean reserveSeats(int n) {
        if (n <= seatsAvailable) {
            seatsAvailable -= n;
            return true;
        }
        return false;
    }

    public void releaseSeats(int n) {
        seatsAvailable += n;
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("Flight[%s] %s -> %s | Departs: %s | Seats: %d | Price: %.2f",
            flightId, origin, destination, departure.format(f), seatsAvailable, price);
    }
}
