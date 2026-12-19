package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.country.CountryDTO;
import com.learning.airline_reservation_system.persistence.dtos.country.CreateCountryRequest;
import com.learning.airline_reservation_system.persistence.dtos.country.UpdateCountryRequest;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CountryMapper {

    CountryDTO toDto(Country country);

    Country createEntity(CreateCountryRequest request);

    @Mapping(target = "cities", ignore = true)
    void updateEntity(UpdateCountryRequest request, @MappingTarget Country country);
}
