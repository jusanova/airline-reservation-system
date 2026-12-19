package com.learning.airline_reservation_system.application.exceptions;

public class StatusInvalidException extends RuntimeException {
    public StatusInvalidException(String message) {
        super(message);
    }
}
