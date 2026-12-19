package com.learning.airline_reservation_system.application.services.aircraft;

import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import com.learning.airline_reservation_system.persistence.repositories.AircraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AircraftSearchServiceImpl implements AircraftSearchService {

    private final AircraftRepository repository;

    @Override
    public List<Aircraft> search(String model, String manufacturer, Integer capacity) {
        model = (model != null && !model.isBlank()) ? model.trim() : null;
        manufacturer = (manufacturer != null && !manufacturer.isBlank()) ? manufacturer.trim() : null;


        if (model != null && manufacturer != null) {
            return findAircraftByModelAndManufacturer(model.trim(), manufacturer.trim());
        }

        if (manufacturer != null && capacity != null) {
            return findAircraftByManufacturerAndCapacity(manufacturer.trim(), capacity);
        }

        if (model != null) {
            return findAircraftByModel(model.trim());
        }

        if (manufacturer != null) {
            return findAircraftByManufacturer(manufacturer.trim());
        }

        if (capacity != null) {
            return findAircraftByCapacity(capacity);
        }

        return List.of();
    }

    private List<Aircraft> findAircraftByModelAndManufacturer(String model, String manufacturer) {
        return repository.findByModelIgnoreCaseAndManufacturerIgnoreCase(model, manufacturer)
                .stream().toList();
    }

    private List<Aircraft> findAircraftByManufacturerAndCapacity(String manufacturer, Integer capacity) {
        return repository.findByManufacturerIgnoreCaseAndCapacity(manufacturer, capacity);
    }

    private List<Aircraft> findAircraftByModel(String model) {
        return repository.findByModelIgnoreCase(model);
    }

    private List<Aircraft> findAircraftByManufacturer(String manufacturer) {
        return repository.findByManufacturerIgnoreCase(manufacturer);
    }

    private List<Aircraft> findAircraftByCapacity(Integer capacity) {
        return repository.findByCapacity(capacity);
    }
}
