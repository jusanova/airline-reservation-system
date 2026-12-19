package com.learning.airline_reservation_system.persistence.dtos.city;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCityRequest(

        @NotBlank(message = "Name is required.")
        String name,

        @NotBlank(message = "Code is required.")
        @Uppercase(message = "Code must be uppercase.")
        @Size(min = 3, max = 3, message = "Code must be exactly 3 characters long.")
        String code,

        @NotNull(message = "Country ID is required.")
        @Positive(message = "Country ID must be positive.")
        Long countryId,

        @NotNull(message = "Timezone ID is required.")
        @Positive(message = "Timezone ID must be positive.")
        Long timezoneId
) {
}
