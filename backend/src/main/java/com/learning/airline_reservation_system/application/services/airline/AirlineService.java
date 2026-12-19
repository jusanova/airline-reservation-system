package com.learning.airline_reservation_system.application.services.airline;

import com.learning.airline_reservation_system.persistence.dtos.airline.AirlineDTO;
import com.learning.airline_reservation_system.persistence.dtos.airline.ChangeAirlineCountryRequest;
import com.learning.airline_reservation_system.persistence.dtos.airline.CreateAirlineRequest;
import com.learning.airline_reservation_system.persistence.dtos.airline.UpdateAirlineRequest;
import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import com.learning.airline_reservation_system.persistence.repositories.AirlineRepository;
import com.learning.airline_reservation_system.persistence.repositories.CountryRepository;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.AirlineMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class AirlineService {

    private static final String AIRLINE_NOT_FOUND = "Airline not found";
    private static final String COUNTRY_NOT_FOUND = "Country not found";

    private final AirlineRepository airlineRepository;
    private final CountryRepository countryRepository;

    private final AirlineMapper mapper;
    private final AirlineSearchService searchService;


    public AirlineDTO getAirlineById(Long id) {
        return mapper.toDto(getAirlineOrThrow(id));
    }


    public List<AirlineDTO> search(String name, String iata, String icao, Long countryId) {
        return searchService.search(name, iata, icao, countryId).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public AirlineDTO createAirline(CreateAirlineRequest request) {
        if (airlineRepository.existsByIataOrIcao(request.iata(), request.icao())) {
            throw new ResourceAlreadyExists("Airline already exists");
        }
        Airline airline = mapper.createEntity(request);
        Country country = getCountryOrThrow(request.countryId());

        airline.setCountry(country);
        return mapper.toDto(airlineRepository.save(airline));
    }


    @Transactional
    public AirlineDTO updateAirline(UpdateAirlineRequest request, Long id) {
        Airline airline = getAirlineOrThrow(id);

        if (!airline.getIata().equals(request.iata())) {
            validateUniqueField(() -> airlineRepository.findByIataIgnoreCase(request.iata()), id);
        }

        if (!airline.getIcao().equals(request.icao())) {
            validateUniqueField(() -> airlineRepository.findByIcaoIgnoreCase(request.icao()), id);
        }

        mapper.updateEntity(request, airline);
        return mapper.toDto(airline);
    }


    @Transactional
    public AirlineDTO changeCountry(ChangeAirlineCountryRequest request, Long id) {
        Airline airline = getAirlineOrThrow(id);
        Country country = getCountryOrThrow(request.countryId());
        airline.setCountry(country);
        return mapper.toDto(airline);
    }


    @Transactional
    public void deleteAirline(Long id) {
        if (!airlineRepository.existsById(id)) {
            throw new ResourceNotFoundException(AIRLINE_NOT_FOUND);
        }
        airlineRepository.deleteById(id);
    }


    private Airline getAirlineOrThrow(Long id) {
        return airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AIRLINE_NOT_FOUND));
    }

    private Country getCountryOrThrow(Long countryId) {
        return countryRepository.findById(countryId)
                .orElseThrow(() -> new ResourceNotFoundException(COUNTRY_NOT_FOUND));
    }

    private void validateUniqueField(Supplier<Optional<Airline>> finder, Long id) {
        finder.get().ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResourceAlreadyExists("Airline already exists with ID: " + existing.getId());
            }
        });
    }
}
