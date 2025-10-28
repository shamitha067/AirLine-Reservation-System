package com.airline;

import java.io.Serializable;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Mode { CASH, CARD, UPI }
    private Mode mode;
    private String details; // simulated e.g., last4 of card, UPI id etc.
    private double amount;

    public Payment(Mode mode, String details, double amount) {
        this.mode = mode;
        this.details = details;
        this.amount = amount;
    }

    public Mode getMode() { return mode; }
    public String getDetails() { return details; }
    public double getAmount() { return amount; }

    @Override
    public String toString() {
        return String.format("Payment[mode=%s, details=%s, amount=%.2f]", mode, details, amount);
    }
}