package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.city.City;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {

    boolean existsByCode(String code);

    Optional<City> findByCodeIgnoreCase(String code);

    List<City> findAllByNameIgnoreCase(String name);

    List<City> findByCountryId(Long countryId);

    List<City> findByNameIgnoreCaseAndCountryId(String name, Long countryId);
}

