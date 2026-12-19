package com.learning.airline_reservation_system.application.services.timezone;

import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;
import com.learning.airline_reservation_system.persistence.repositories.TimezoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TimezoneSearchServiceImpl implements TimezoneSearchService {

    private final TimezoneRepository repository;

    @Override
    public List<Timezone> search(String name, Short utcOffsetMinutes) {

        name = (name != null && !name.isBlank()) ? name.trim() : null;

        if (name != null && utcOffsetMinutes != null) {
            return findTimezoneByNameAndOffsetMinutes(name.trim(), utcOffsetMinutes);
        }

        if (name != null) {
            return findTimezoneByName(name.trim());
        }

        if (utcOffsetMinutes != null) {
            return findTimezoneByOffsetMinutes(utcOffsetMinutes);
        }

        return List.of();
    }

    private List<Timezone> findTimezoneByNameAndOffsetMinutes(String name, Short utcOffsetMinutes) {
        return repository.findByTzNameContainingIgnoreCaseAndUtcOffsetMinutes(name, utcOffsetMinutes).stream()
                .toList();
    }

    private List<Timezone> findTimezoneByOffsetMinutes(Short utcOffsetMinutes) {
        return repository.findAllByUtcOffsetMinutes(utcOffsetMinutes).stream()
                .toList();
    }

    private List<Timezone> findTimezoneByName(String name) {
        return repository.findByTzNameContainingIgnoreCase(name).stream()
                .toList();
    }
}
