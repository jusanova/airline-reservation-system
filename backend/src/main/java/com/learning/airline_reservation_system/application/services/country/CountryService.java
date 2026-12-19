package com.learning.airline_reservation_system.application.services.country;

import com.learning.airline_reservation_system.persistence.dtos.country.CountryDTO;
import com.learning.airline_reservation_system.persistence.dtos.country.CreateCountryRequest;
import com.learning.airline_reservation_system.persistence.dtos.country.UpdateCountryRequest;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.CountryMapper;
import com.learning.airline_reservation_system.persistence.repositories.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CountryService {

    private static final String COUNTRY_NOT_FOUND = "Country not found";

    private final CountrySearchService searchService;
    private final CountryRepository repository;
    private final CountryMapper mapper;

    public CountryDTO getCountryById(Long id) {
        Country country = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COUNTRY_NOT_FOUND));
        return mapper.toDto(country);
    }


    public List<CountryDTO> search(String name, String code) {
        return searchService.search(name, code).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public CountryDTO createCountry(CreateCountryRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ResourceAlreadyExists(
                    "Country already exists with code: " + request.code()
            );
        }

        Country country = mapper.createEntity(request);
        return mapper.toDto(repository.save(country));
    }


    @Transactional
    public CountryDTO updateCountry(UpdateCountryRequest request, Long id) {
        Country country = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COUNTRY_NOT_FOUND));

        if (!country.getCode().equals(request.code())) {
            repository.findByCodeIgnoreCase(request.code())
                    .ifPresent(existing -> {
                        throw new ResourceAlreadyExists(
                                "Country already exists with code: " + request.code()
                        );
                    });
        }

        mapper.updateEntity(request, country);
        return mapper.toDto(country);
    }


    @Transactional
    public void deleteCountryById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(COUNTRY_NOT_FOUND);
        }
        repository.deleteById(id);
    }
}