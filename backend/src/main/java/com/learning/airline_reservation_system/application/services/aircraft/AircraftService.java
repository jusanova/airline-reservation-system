package com.learning.airline_reservation_system.application.services.aircraft;

import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.AircraftMapper;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.AircraftDTO;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.CreateAircraftRequest;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.UpdateAircraftRequest;
import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import com.learning.airline_reservation_system.persistence.repositories.AircraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class AircraftService {

    private static final String AIRCRAFT_NOT_FOUND = "Aircraft not found";

    private final AircraftRepository repository;
    private final AircraftMapper mapper;
    private final AircraftSearchService searchService;

    public AircraftDTO getAircraftById(Long id) {
        Aircraft aircraft = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRCRAFT_NOT_FOUND));
        return mapper.toDto(aircraft);
    }

    public List<AircraftDTO> search(String model, String manufacturer, Integer capacity) {
        return searchService.search(model, manufacturer, capacity).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public AircraftDTO createAircraft(CreateAircraftRequest request) {
        if (repository.existsByModelAndManufacturer(request.model(), request.manufacturer())) {
            throw new ResourceAlreadyExists(
                    "Aircraft already exists with model: " + request.model() +
                            " and manufacturer: " + request.manufacturer()
            );
        }

        Aircraft aircraft = mapper.createEntityFromDto(request);
        return mapper.toDto(repository.save(aircraft));
    }


    @Transactional
    public AircraftDTO updateAircraft(UpdateAircraftRequest request, Long id) {
        Aircraft aircraft = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRCRAFT_NOT_FOUND));

        if (!aircraft.getManufacturer().equalsIgnoreCase(request.manufacturer()) ||
                aircraft.getModel().equalsIgnoreCase(request.model())) {

            validateUnique(() -> repository.findByModelIgnoreCaseAndManufacturerIgnoreCase(
                    request.model(), request.manufacturer()), id
            );
        }

        mapper.updateEntityFromDto(request, aircraft);
        return mapper.toDto(aircraft);
    }


    @Transactional
    public void deleteAircraft(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(AIRCRAFT_NOT_FOUND);
        }
        repository.deleteById(id);
    }

    private void validateUnique(Supplier<Optional<Aircraft>> finder, Long id) {
        finder.get().ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResourceAlreadyExists("Aircraft already exist, ID: " + existing.getId());
            }
        });
    }
}
