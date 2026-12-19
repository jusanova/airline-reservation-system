package com.learning.airline_reservation_system.application.services.country;

import com.learning.airline_reservation_system.persistence.entities.country.Country;

import java.util.List;

public interface CountrySearchService {
    List<Country> search(String name, String code);
}
