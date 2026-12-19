package com.learning.airline_reservation_system.application.exceptions;

public class InvalidInputDataException extends RuntimeException {
    public InvalidInputDataException(String message) {
        super(message);
    }
}
