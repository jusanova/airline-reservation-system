package com.learning.airline_reservation_system.persistence.entities.flight;

import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import com.learning.airline_reservation_system.persistence.entities.airline.Airline;
import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import com.learning.airline_reservation_system.persistence.entities.route.Route;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Flight extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flight_id")
    private Long id;

    @Column(nullable = false)
    private String flightNumber;

    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer availableSeats;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status;
}