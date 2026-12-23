package com.learning.airline_reservation_system.persistence.documents;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(indexName = "flights", createIndex = false) // index + mapping are created by FlightSearchIndexInitializer
@Getter @Setter
public class FlightSearchDocument {

    @Id
    private Long id;

    private String flightNumber;

    private String originAirportCode;
    private String originAirportName;
    private String originCityCode;
    private String originCityName;
    private String originCountryCode;
    private String originCountryName;

    private String destinationAirportCode;
    private String destinationAirportName;
    private String destinationCityCode;
    private String destinationCityName;
    private String destinationCountryCode;
    private String destinationCountryName;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime departureTime;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime arrivalTime;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate departureDate;


    private String airlineCode;
    private String airlineName;
    private String aircraftModel;
    private String aircraftManufacturer;

    private BigDecimal price;
    private Integer availableSeats;
    private String status;
    private int stops;
}