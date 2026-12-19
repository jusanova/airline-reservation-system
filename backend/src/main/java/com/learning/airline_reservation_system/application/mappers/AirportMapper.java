package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.airport.AirportDTO;
import com.learning.airline_reservation_system.persistence.dtos.airport.CreateAirportRequest;
import com.learning.airline_reservation_system.persistence.dtos.airport.UpdateAirportRequest;
import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AirportMapper {

    @Mapping(target = "country", source = "city.country.name")
    @Mapping(target = "city", source = "city.name")
    AirportDTO toDto(Airport airport);

    Airport createEntityFromDto(CreateAirportRequest request);

    void updateEntityFromDto(UpdateAirportRequest request, @MappingTarget Airport airport);
}
