package com.learning.airline_reservation_system.application.services.country;

import com.learning.airline_reservation_system.persistence.entities.country.Country;
import com.learning.airline_reservation_system.persistence.repositories.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CountrySearchServiceImpl implements CountrySearchService {

    private final CountryRepository repository;


    @Override
    public List<Country> search(String name, String code) {
        name = (name != null && !name.isBlank()) ? name.trim() : null;
        code = (code != null && !code.isBlank()) ? code.trim() : null;

        if (name != null && code != null) {
            return findCountriesByNameAndCodeByNameAndCode(name, code);
        }

        if (name != null) {
            return findCountriesByName(name);
        }

        if (code != null) {
            return findCountriesByCode(code);
        }

        return repository.findAll();
    }

    private List<Country> findCountriesByNameAndCodeByNameAndCode(String name, String code) {
        return repository.findByNameIgnoreCaseAndCodeIgnoreCase(name, code)
                .stream()
                .toList();
    }

    private List<Country> findCountriesByName(String name) {
        return repository.findByNameIgnoreCase(name)
                .stream()
                .toList();
    }

    private List<Country> findCountriesByCode(String code) {
        return repository.findByCodeIgnoreCase(code).stream()
                .toList();
    }
}
