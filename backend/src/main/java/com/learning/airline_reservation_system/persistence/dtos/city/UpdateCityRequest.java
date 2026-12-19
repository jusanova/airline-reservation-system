package com.learning.airline_reservation_system.persistence.dtos.city;

import com.learning.airline_reservation_system.application.validations.upppercase.Uppercase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCityRequest(

        @NotBlank(message = "Name is required.")
        String name,

        @NotBlank(message = "Code is required.")
        @Uppercase(message = "Code must be uppercase.")
        @Size(min = 3, max = 3, message = "Code must be exactly 3 characters long.")
        String code
) {
}
