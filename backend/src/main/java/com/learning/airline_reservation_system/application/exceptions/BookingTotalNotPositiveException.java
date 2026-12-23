package com.learning.airline_reservation_system.application.exceptions;

public class BookingTotalNotPositiveException extends RuntimeException {
    public BookingTotalNotPositiveException(String message) {
        super(message);
    }
}
