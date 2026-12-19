package com.learning.airline_reservation_system.application.services.city;

import com.learning.airline_reservation_system.persistence.entities.city.City;

import java.util.List;

public interface CitySearchService {

    List<City> search(String name, String code, Long countryId);
}
