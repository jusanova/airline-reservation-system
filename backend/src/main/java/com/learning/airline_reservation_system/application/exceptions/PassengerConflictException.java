package com.learning.airline_reservation_system.application.exceptions;

public class PassengerConflictException extends RuntimeException {
    public PassengerConflictException(String message) {
        super(message);
    }
}
