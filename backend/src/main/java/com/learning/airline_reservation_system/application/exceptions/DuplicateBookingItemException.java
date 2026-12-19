package com.learning.airline_reservation_system.application.exceptions;


public class DuplicateBookingItemException extends RuntimeException {

    public DuplicateBookingItemException(Long passengerId, Long flightId) {
        super("Passenger " + passengerId + " is already booked on flight " + flightId + " in this booking");
    }
}


