package com.learning.airline_reservation_system.application.services.aircraft;

import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;

import java.util.List;

public interface AircraftSearchService {

    List<Aircraft> search(String model, String manufacturer, Integer capacity);
}
