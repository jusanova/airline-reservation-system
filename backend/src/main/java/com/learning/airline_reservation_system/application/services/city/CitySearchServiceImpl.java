package com.learning.airline_reservation_system.application.services.city;

import com.learning.airline_reservation_system.persistence.entities.city.City;
import com.learning.airline_reservation_system.persistence.repositories.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CitySearchServiceImpl implements CitySearchService {

    private final CityRepository repository;

    @Override
    public List<City> search(String name, String code, Long countryId) {
        name = (name != null && !name.isBlank()) ? name.trim() : null;
        code = (code != null && !code.isBlank()) ? code.trim() : null;

        if (name != null && countryId != null) {
            return findCityByNameAndCountry(name.trim(), countryId);
        }

        if (name != null) {
            return findCitiesByName(name.trim());
        }

        if (code != null) {
            return findCityByCode(code.trim());
        }

        if (countryId != null) {
            return findCitiesByCountry(countryId);
        }
        return List.of();
    }

    private List<City> findCityByNameAndCountry(String name, Long countryId) {
        return repository.findByNameIgnoreCaseAndCountryId(name, countryId).stream()
                .toList();
    }

    private List<City> findCitiesByCountry(Long countryId) {
        return repository.findByCountryId(countryId).stream()
                .toList();
    }

    private List<City> findCityByCode(String code) {
        return repository.findByCodeIgnoreCase(code)
                .stream()
                .toList();
    }

    private List<City> findCitiesByName(String name) {
        return repository.findAllByNameIgnoreCase(name).stream()
                .toList();
    }
}
