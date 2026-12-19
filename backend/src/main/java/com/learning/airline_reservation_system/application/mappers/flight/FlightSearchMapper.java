package com.learning.airline_reservation_system.application.mappers.flight;

import com.learning.airline_reservation_system.persistence.documents.FlightSearchDocument;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightSearchItemDTO;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FlightSearchMapper {

    // origin
    @Mapping(target = "originAirportCode", source = "route.origin.iata")
    @Mapping(target = "originAirportName", source = "route.origin.name")
    @Mapping(target = "originCityCode", source = "route.origin.city.code")
    @Mapping(target = "originCityName", source = "route.origin.city.name")
    @Mapping(target = "originCountryCode", source = "route.origin.city.country.code")
    @Mapping(target = "originCountryName", source = "route.origin.city.country.name")

    // destination
    @Mapping(target = "destinationAirportCode", source = "route.destination.iata")
    @Mapping(target = "destinationAirportName", source = "route.destination.name")
    @Mapping(target = "destinationCityCode", source = "route.destination.city.code")
    @Mapping(target = "destinationCityName", source = "route.destination.city.name")
    @Mapping(target = "destinationCountryCode", source = "route.destination.city.country.code")
    @Mapping(target = "destinationCountryName", source = "route.destination.city.country.name")

    // route
    @Mapping(target = "stops", source = "route.stops")

    // timings
    @Mapping(target = "departureTime", source = "departureTime")
    @Mapping(target = "arrivalTime", source = "arrivalTime")
    // derived field
    @Mapping(target = "departureDate", expression = "java(flight.getDepartureTime().toLocalDate())")

    // airline
    @Mapping(target = "airlineCode", source = "airline.iata")
    @Mapping(target = "airlineName", source = "airline.name")

    // aircraft
    @Mapping(target = "aircraftModel", source = "aircraft.model")
    @Mapping(target = "aircraftManufacturer", source = "aircraft.manufacturer")

    // misc
    @Mapping(target = "status", expression = "java(flight.getStatus().name())")
    FlightSearchDocument toDocument(Flight flight);

    @Mapping(target = "direct", expression = "java(doc.getStops() == 0)")
    FlightSearchItemDTO toResultDto(FlightSearchDocument doc);
}
