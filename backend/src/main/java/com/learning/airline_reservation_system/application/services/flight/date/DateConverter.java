package com.learning.airline_reservation_system.application.services.flight.date;

import java.time.LocalDate;

public interface DateConverter {
    LocalDate fromString(String date);
}
