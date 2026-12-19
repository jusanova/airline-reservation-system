package com.learning.airline_reservation_system.persistence.entities.flight;

public enum FlightStatus {
    SCHEDULED,
    DELAYED,
    CANCELED,
    COMPLETED;

    public static FlightStatus fromString(String value) {
        if (value == null) {
            return SCHEDULED;
        }
       return FlightStatus.valueOf(value.toUpperCase());
    }
}
