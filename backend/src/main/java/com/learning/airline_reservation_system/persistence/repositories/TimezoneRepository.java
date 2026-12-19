package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TimezoneRepository extends JpaRepository<Timezone, Long> {

    boolean existsByTzNameIgnoreCase(String tzName);

    Optional<Timezone> findByTzNameIgnoreCase(String tzName);

    List<Timezone> findAllByUtcOffsetMinutes(Short utcOffsetMinutes);

    List<Timezone> findByTzNameContainingIgnoreCaseAndUtcOffsetMinutes(String name, Short utcOffsetMinutes);

    List<Timezone> findByTzNameContainingIgnoreCase(String name);
}
