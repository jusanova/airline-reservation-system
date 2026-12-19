package com.learning.airline_reservation_system.application.exceptions;

public class InvalidDepartureArrivalTime extends RuntimeException {
    public InvalidDepartureArrivalTime(String message) {
        super(message);
    }
}
