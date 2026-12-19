package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.city.CityDTO;
import com.learning.airline_reservation_system.persistence.dtos.city.CreateCityRequest;
import com.learning.airline_reservation_system.persistence.dtos.city.UpdateCityRequest;
import com.learning.airline_reservation_system.persistence.entities.city.City;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CityMapper {

    @Mapping(target = "countryId", source = "country.id")
    @Mapping(target = "timezoneId", source = "timezone.id")
    CityDTO toDto(City city);

    City createEntity(CreateCityRequest request);

    void updateEntity(UpdateCityRequest request, @MappingTarget City city);
}
