package com.learning.airline_reservation_system.application.services.city;

import com.learning.airline_reservation_system.persistence.dtos.city.*;
import com.learning.airline_reservation_system.persistence.dtos.city.*;
import com.learning.airline_reservation_system.persistence.entities.city.City;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;
import com.learning.airline_reservation_system.persistence.repositories.TimezoneRepository;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.CityMapper;
import com.learning.airline_reservation_system.persistence.repositories.CityRepository;
import com.learning.airline_reservation_system.persistence.repositories.CountryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private static final String CITY_NOT_FOUND = "City not found";
    private static final String COUNTRY_NOT_FOUND = "Country not found";
    private static final String TIMEZONE_NOT_FOUND = "Timezone not found";

    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;
    private final TimezoneRepository timezoneRepository;

    private final CitySearchService searchService;
    private final CityMapper mapper;


    public CityDTO getCityById(Long id) {
        return mapper.toDto(getCityOrThrow(id));
    }


    public List<CityDTO> search(String name, String code, Long countryId) {
        return searchService.search(name, code, countryId).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public CityDTO createCity(CreateCityRequest request) {
        if (cityRepository.existsByCode(request.code())) {
            throw new ResourceAlreadyExists(
                    "City already exists with code: " + request.code()
            );
        }

        Country country = getCountryOrThrow(request.countryId());
        Timezone timezone = getTimezoneOrThrow(request.timezoneId());

        City city = mapper.createEntity(request);
        city.setCountry(country);
        city.setTimezone(timezone);
        return mapper.toDto( cityRepository.save(city));
    }


    @Transactional
    public CityDTO updateCity(UpdateCityRequest request, Long id) {
        City city = getCityOrThrow(id);

        if (!city.getCode().equalsIgnoreCase(request.code())) {
            cityRepository.findByCodeIgnoreCase(request.code())
                    .ifPresent(existing -> {
                        if (!existing.getCode().equalsIgnoreCase(city.getCode())) {
                            throw new ResourceAlreadyExists(
                                    "City already exists with code: " + existing.getCode()
                            );
                        }
                    });
        }
        mapper.updateEntity(request, city);
        return mapper.toDto(city);
    }


    @Transactional
    public CityDTO changeCountry(ChangeCityCountryRequest request, Long id) {
        City city = getCityOrThrow(id);
        Country country = getCountryOrThrow(request.countryId());
        city.setCountry(country);
        return mapper.toDto(city);
    }


    @Transactional
    public CityDTO changeTimezone(ChangeCityTimezoneRequest request, Long id) {
        City city = getCityOrThrow(id);
        Timezone timezone = getTimezoneOrThrow(request.timezoneId());
        city.setTimezone(timezone);
        return mapper.toDto(city);
    }


    @Transactional
    public void deleteCityById(Long id) {
        if (!cityRepository.existsById(id)) {
            throw new ResourceNotFoundException(CITY_NOT_FOUND);
        }
        cityRepository.deleteById(id);
    }


    private City getCityOrThrow(Long id) {
        return cityRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(CITY_NOT_FOUND));
    }

    private Country getCountryOrThrow(Long id) {
        return countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COUNTRY_NOT_FOUND));
    }

    private Timezone getTimezoneOrThrow(Long id) {
        return timezoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(TIMEZONE_NOT_FOUND));
    }
}

