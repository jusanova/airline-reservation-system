package com.learning.airline_reservation_system.application.exceptions;

public class SameOriginAndDestinationException extends RuntimeException {
    public SameOriginAndDestinationException(String message) {
        super(message);
    }
}
