package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

public interface AirportRepository extends JpaRepository<Airport, Long> {

    boolean existsByIataOrIcao(String iata, String icao);

    Optional<Airport> findByIataIgnoreCase(String iata);

    Optional<Airport> findByIcaoIgnoreCase(String icao);

    List<Airport> findByNameIgnoreCase(String name);

    List<Airport> findByCityId(Long cityId);

    @Query("""
            SELECT a
            FROM Airport a
            JOIN a.city ct
            JOIN ct.country c
            WHERE c.id =:countryId
            """
    )
    List<Airport> findByCountryId(@Param("countryId") Long countryId);

    @Query("""
            SELECT a
            FROM Airport a
            JOIN a.city ct
            WHERE LOWER(ct.code) = LOWER(:cityCode)
            """
    )
    List<Airport> findByCityCodeIgnoreCase(@Param("cityCode") String cityCode);

    @Query("""
            SELECT a
            FROM Airport a
            JOIN a.city ct
            WHERE LOWER(ct.name) = LOWER(:cityName)
            """
    )
    List<Airport> findByCityNameIgnoreCase(@Param("cityName") String cityName);

    @Query("""
            SELECT a
            FROM Airport a
            JOIN a.city ct
            JOIN ct.country c
            WHERE LOWER(c.code) = LOWER(:countryCode)
            """)
    List<Airport> findByCountryCodeIgnoreCase(@Param("countryCode") String countryCode);

    @Query("""
            SELECT a
            FROM Airport a
            JOIN a.city ct
            JOIN ct.country c
            WHERE LOWER(c.name) = LOWER(:countryName)
            """)
    List<Airport> findByCountryNameIgnoreCase(@Param("countryName") String countryName);
}

