package com.airline;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    private String reservationId;
    private Flight flight;
    private Passenger passenger;
    private int seatsBooked;
    private Payment payment;
    private LocalDateTime bookedAt;

    public Reservation(Flight flight, Passenger passenger, int seatsBooked, Payment payment) {
        this.reservationId = generateReservationId();
        this.flight = flight;
        this.passenger = passenger;
        this.seatsBooked = seatsBooked;
        this.payment = payment;
        this.bookedAt = LocalDateTime.now();
    }

    private String generateReservationId() {
        // short PNR: first 4 of UUID
        return "PNR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public String getReservationId() { return reservationId; }
    public Flight getFlight() { return flight; }
    public Passenger getPassenger() { return passenger; }
    public int getSeatsBooked() { return seatsBooked; }
    public Payment getPayment() { return payment; }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("Reservation %s | %s | Passenger: %s | Seats: %d | Amount: %.2f | BookedAt: %s\nPayment: %s",
            reservationId, flight.getFlightId(), passenger.getName(), seatsBooked, payment.getAmount(), bookedAt.format(f), payment.toString());
    }
}
