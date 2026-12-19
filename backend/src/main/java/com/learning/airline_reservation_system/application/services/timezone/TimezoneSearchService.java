package com.learning.airline_reservation_system.application.services.timezone;

import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;

import java.util.List;

public interface TimezoneSearchService {

    List<Timezone> search(String name, Short utcOffsetMinutes);
}
