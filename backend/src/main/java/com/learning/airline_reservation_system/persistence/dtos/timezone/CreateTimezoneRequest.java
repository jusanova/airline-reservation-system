package com.learning.airline_reservation_system.persistence.dtos.timezone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTimezoneRequest(

        @NotBlank(message = "Name is required.")
        String tzName,

        @NotNull(message = "UTC Offset minutes are required.")
        Short utcOffsetMinutes
) {
}
