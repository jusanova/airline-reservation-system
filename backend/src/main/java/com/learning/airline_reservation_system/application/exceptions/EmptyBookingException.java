package com.learning.airline_reservation_system.application.exceptions;

public class EmptyBookingException extends RuntimeException {
    public EmptyBookingException(String message) {
        super(message);
    }
}
