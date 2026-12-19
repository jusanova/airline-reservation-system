package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AirlineRepository extends JpaRepository<Airline, Long> {

    boolean existsByIataOrIcao(String iata, String icao);

    Optional<Airline> findByIataIgnoreCase(String iata);

    Optional<Airline> findByIcaoIgnoreCase(String icao);

    List<Airline> findByNameIgnoreCase(String name);

    List<Airline> findByCountryId(Long countryId);

    List<Airline> findByCountryIdAndNameIgnoreCase(Long countryId, String name);
}
