package com.learning.airline_reservation_system.persistence.dtos.city;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeCityTimezoneRequest(

        @NotNull(message = "Timezone id is required.")
        @Positive(message = "Timezone id must be positive.")
        Long timezoneId
) {
}
