package com.learning.airline_reservation_system.application.mappers.flight;

import com.learning.airline_reservation_system.persistence.dtos.flight.CreateFlightRequest;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.UpdateFlightRequest;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface FlightMapper {

    @Mapping(target = "airlineId", source = "airline.id")
    @Mapping(target = "routeId", source = "route.id")
    @Mapping(target = "aircraftId", source = "aircraft.id")
    FlightDTO toDto(Flight flight);

    Flight createFlight(CreateFlightRequest request);

    @Mapping(target = "status", qualifiedByName = "mapStatus")
    void updateFlight(UpdateFlightRequest request, @MappingTarget Flight flight);

    @Named("mapStatus")
    default FlightStatus mapStatus(String status) {
        return FlightStatus.fromString(status);
    }
}
