package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import org.springframework.data.domain.Pageable;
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

    @Query("""
            SELECT a
            FROM Airport a
            JOIN FETCH a.city ct
            JOIN FETCH ct.country c
            WHERE LOWER(a.iata) = :term
               OR LOWER(ct.code) = :term
               OR LOWER(a.name) LIKE :contains
               OR LOWER(ct.name) LIKE :contains
               OR LOWER(c.name) LIKE :prefix
            ORDER BY
               CASE
                   WHEN LOWER(a.iata) = :term THEN 0
                   WHEN LOWER(ct.code) = :term THEN 1
                   WHEN LOWER(ct.name) LIKE :prefix THEN 2
                   WHEN LOWER(a.name) LIKE :prefix THEN 3
                   WHEN LOWER(ct.name) LIKE :contains THEN 4
                   WHEN LOWER(a.name) LIKE :contains THEN 5
                   ELSE 6
               END,
               ct.name, a.name
            """)
    List<Airport> suggest(@Param("term") String term,
                          @Param("prefix") String prefix,
                          @Param("contains") String contains,
                          Pageable pageable);
}
