package com.learning.airline_reservation_system.application.exceptions;

import java.time.LocalDate;

public class InvalidFlightSearchDateException extends RuntimeException {

    public InvalidFlightSearchDateException(String message) {
        super(message);
    }

    public static InvalidFlightSearchDateException pastDate(LocalDate date) {
        return new InvalidFlightSearchDateException(
                "Flight search date cannot be in the past: " + date
        );
    }

    public static InvalidFlightSearchDateException returnBeforeDeparture(LocalDate depart, LocalDate ret) {
        return new InvalidFlightSearchDateException(
                "Return date cannot be before departure date. Departure: " + depart + ", Return: " + ret
        );
    }
}