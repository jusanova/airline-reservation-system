package com.learning.airline_reservation_system.persistence.entities.route;

import com.learning.airline_reservation_system.persistence.entities.airport.Airport;
import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Route extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "route_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "origin_airport_id", nullable = false)
    private Airport origin;

    @ManyToOne
    @JoinColumn(name = "destination_airport_id", nullable = false)
    private Airport destination;

    @Column(nullable = false)
    private Integer stops;

    @Column(nullable = false, unique = true)
    private String routeCode;
}