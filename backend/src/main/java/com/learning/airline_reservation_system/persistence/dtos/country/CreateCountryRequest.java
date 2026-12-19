package com.learning.airline_reservation_system.persistence.dtos.country;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCountryRequest(

        @NotBlank(message = "Name is required.")
        String name,

        @NotBlank(message = "Code is required.")
        @Uppercase(message = "Code must be uppercase.")
        @Size(min = 2, max = 2, message = "Country code must consist of exactly 2 letters.")
        String code
) {
}
