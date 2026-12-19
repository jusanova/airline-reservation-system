package com.learning.airline_reservation_system.application.services.timezone;

import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.TimezoneMapper;
import com.learning.airline_reservation_system.persistence.dtos.timezone.CreateTimezoneRequest;
import com.learning.airline_reservation_system.persistence.dtos.timezone.TimezoneDTO;
import com.learning.airline_reservation_system.persistence.dtos.timezone.UpdateTimezoneRequest;
import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;
import com.learning.airline_reservation_system.persistence.repositories.TimezoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TimezoneService {

    private static final String TIMEZONE_NOT_FOUND = "Timezone not found";

    private final TimezoneSearchService searchService;
    private final TimezoneRepository repository;
    private final TimezoneMapper mapper;


    public TimezoneDTO getTimezoneById(Long id) {
        Timezone timezone = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(TIMEZONE_NOT_FOUND));
        return mapper.toDto(timezone);
    }


    public List<TimezoneDTO> search(String name, Short utcOffsetMinutes) {
        return searchService.search(name, utcOffsetMinutes).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public TimezoneDTO createTimezone(CreateTimezoneRequest request) {
        if (repository.existsByTzNameIgnoreCase(request.tzName())) {
            throw new ResourceAlreadyExists(
                    "Timezone already exists with name: " + request.tzName()
            );
        }
        Timezone newTimezone = mapper.createEntity(request);
        return mapper.toDto(repository.save(newTimezone));
    }


    @Transactional
    public TimezoneDTO updateTimezone(UpdateTimezoneRequest request, Long id) {
        Timezone timezone = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(TIMEZONE_NOT_FOUND));

        if (!timezone.getTzName().equalsIgnoreCase(request.tzName())) {
            repository.findByTzNameIgnoreCase(request.tzName())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new ResourceAlreadyExists(
                                    "Timezone already exists with name: " + request.tzName()
                            );
                        }
                    });
        }

        mapper.updateEntity(request, timezone);
        return mapper.toDto(timezone);
    }


    @Transactional
    public void deleteTimezone(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(TIMEZONE_NOT_FOUND);
        }
        repository.deleteById(id);
    }
}
