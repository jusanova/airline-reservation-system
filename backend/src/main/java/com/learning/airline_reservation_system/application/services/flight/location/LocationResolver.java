package com.learning.airline_reservation_system.application.services.flight.location;

import java.util.List;

public interface LocationResolver {
    List<String> resolveToAirportCodes(String value);
}
