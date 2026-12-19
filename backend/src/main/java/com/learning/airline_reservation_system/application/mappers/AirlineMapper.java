package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.airline.AirlineDTO;
import com.learning.airline_reservation_system.persistence.dtos.airline.CreateAirlineRequest;
import com.learning.airline_reservation_system.persistence.dtos.airline.UpdateAirlineRequest;
import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AirlineMapper {

    @Mapping(target = "countryId", source = "country.id")
    AirlineDTO toDto(Airline airline);

    Airline createEntity(CreateAirlineRequest request);

    void updateEntity(UpdateAirlineRequest request, @MappingTarget Airline airline);
}
