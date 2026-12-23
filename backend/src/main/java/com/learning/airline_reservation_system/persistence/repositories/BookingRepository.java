package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByStatusAndBookingDateBefore(BookingStatus status, LocalDateTime cutoff);
}
