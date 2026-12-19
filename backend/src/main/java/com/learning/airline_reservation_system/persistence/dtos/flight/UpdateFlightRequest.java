package com.learning.airline_reservation_system.persistence.dtos.flight;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.learning.airline_reservation_system.application.validations.status.ValidFlightStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UpdateFlightRequest(

        @NotBlank(message = "Flight number is required.")
        String flightNumber,

        @NotNull(message = "Route ID is required.")
        Long routeId,

        @NotNull(message = "Airline ID is required.")
        Long airlineId,

        @NotNull(message = "Aircraft ID is required.")
        Long aircraftId,

        @NotNull(message = "Departure time is required.")
        @FutureOrPresent
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime departureTime,

        @NotNull(message = "Arrival time is required.")
        @FutureOrPresent
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime arrivalTime,

        @NotNull(message = "Flight price is required.")
        @Min(value = 0)
        BigDecimal price,

        @NotBlank(message = "Flight status must be provided.")
        @ValidFlightStatus
        String status
) {
}
