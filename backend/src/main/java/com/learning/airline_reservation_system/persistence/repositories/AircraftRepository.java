package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {

    boolean existsByModelAndManufacturer(String model, String manufacturer);

    Optional<Aircraft> findByModelIgnoreCaseAndManufacturerIgnoreCase(String model, String manufacturer);

    List<Aircraft> findByModelIgnoreCase(String model);

    List<Aircraft> findByManufacturerIgnoreCase(String manufacturer);

    List<Aircraft> findByCapacity(Integer capacity);

    List<Aircraft> findByManufacturerIgnoreCaseAndCapacity(String manufacturer, Integer capacity);
}
