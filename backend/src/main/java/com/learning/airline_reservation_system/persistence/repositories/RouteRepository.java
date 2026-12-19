package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.route.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long>, JpaSpecificationExecutor<Route> {

    @Query("""
                SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
                FROM Route r
                WHERE r.origin.id =:originAirportId
                  AND r.destination.id =:destinationAirportId
            """)
    boolean existsByOriginAndDestination(
            @Param("originAirportId") Long originAirportId,
            @Param("destinationAirportId") Long destinationAirportId
    );

    @Query("""
            SELECT r
            FROM Route r
            JOIN r.destination d
            WHERE LOWER(d.iata) = LOWER(:airportIata)
            """)
    List<Route> findByDestinationAirport(String airportIata);

    @Query("""
            SELECT r
            FROM Route r
            JOIN r.origin o
            WHERE LOWER(o.iata) = LOWER(:airportIata)
            """)
    List<Route> findByOriginAirport(String airportIata);

    @Query("""
            SELECT r
            FROM Route r
            JOIN r.origin o
            JOIN r.destination d
            WHERE LOWER(o.iata) = LOWER(:originAirportIata) AND
                  LOWER(d.iata) = LOWER(:destAirportIata)
            """)
    List<Route> findByOriginAndDestinationAirport(String originAirportIata, String destAirportIata);
}
