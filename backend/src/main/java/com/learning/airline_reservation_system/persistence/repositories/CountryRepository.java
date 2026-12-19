package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.country.Country;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Long> {

    boolean existsByCode(String code);

    Optional<Country> findByCodeIgnoreCase(String code);

    List<Country> findByNameIgnoreCase(String name);

    List<Country> findByNameIgnoreCaseAndCodeIgnoreCase(String name, String code);
}
