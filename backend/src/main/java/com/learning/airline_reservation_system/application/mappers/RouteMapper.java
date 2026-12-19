package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.route.CreateRouteRequest;
import com.learning.airline_reservation_system.persistence.dtos.route.RouteDTO;
import com.learning.airline_reservation_system.persistence.entities.route.Route;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {AirportMapper.class})
public interface RouteMapper {

    RouteDTO toDto(Route route);

    Route createEntity(CreateRouteRequest request);
}