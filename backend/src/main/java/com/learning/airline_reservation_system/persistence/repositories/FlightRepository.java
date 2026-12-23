package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    /**
     * Atomically takes one seat. Returns 0 when the flight is already full,
     * so two parallel bookings can never both get the last seat.
     */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Flight f SET f.availableSeats = f.availableSeats - 1 WHERE f.id = :flightId AND f.availableSeats > 0")
    int reserveSeat(@Param("flightId") Long flightId);

    /** Atomically gives one seat back (item removed, flight changed or booking canceled). */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Flight f SET f.availableSeats = f.availableSeats + 1 WHERE f.id = :flightId")
    int releaseSeat(@Param("flightId") Long flightId);
}
