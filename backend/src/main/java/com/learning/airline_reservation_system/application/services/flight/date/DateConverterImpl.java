package com.learning.airline_reservation_system.application.services.flight.date;

import com.learning.airline_reservation_system.application.exceptions.InvalidInputDataException;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.LocalDate;

@Component
public class DateConverterImpl implements DateConverter {

    @Override
    public LocalDate fromString(String value) {
        if (value == null) {
            throw new InvalidInputDataException("Date must be provided in 'YYMMDD' format.");
        }

        if (!value.matches("\\d{6}")) {
            throw new InvalidInputDataException(
                    "Date must be in 'YYMMDD' numeric format (e.g. 260201). Provided: " + value
            );
        }

        int year = Integer.parseInt("20" + value.substring(0, 2));
        int month = Integer.parseInt(value.substring(2, 4));
        int day = Integer.parseInt(value.substring(4, 6));

        try {
            return LocalDate.of(year, month, day);
        } catch (DateTimeException ex) {
            throw new InvalidInputDataException(
                    "Invalid calendar date in 'YYMMDD' format: " + value
            );
        }
    }
}
