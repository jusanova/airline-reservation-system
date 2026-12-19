package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {

    Optional<BookingItem> findByBookingIdAndPassengerIdAndFlightId(UUID bookingId, Long passengerId, Long id);

    List<BookingItem> findByPassengerIdAndFlightId(Long passengerId, Long id);
}
