package com.learning.airline_reservation_system.application.exceptions;

public class NoSeatsAvailableException extends RuntimeException {
    public NoSeatsAvailableException(String flightNumber) {
        super("No seats left on flight " + flightNumber + ".");
    }
}
