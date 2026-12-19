package com.learning.airline_reservation_system.persistence.dtos.aircraft;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record CreateAircraftRequest(

        @NotBlank(message = "Model is required.")
        String model,

        @NotBlank(message = "Manufacturer is required.")
        String manufacturer,

        @NotNull(message = "Capacity is required.")
        @Positive(message = "Capacity must be positive.")
        @Min(value = 9, message = "Minimum capacity is 9 passengers.")
        Integer capacity
) {
}

