package com.learning.airline_reservation_system.persistence.dtos.country;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;

public record UpdateCountryRequest(
        @NotBlank(message = "Name must be provided.")
        String name,

        @NotBlank(message = "Code must be provided.")
        @Uppercase(message = "Code must be in uppercase.")
        String code
) { }
