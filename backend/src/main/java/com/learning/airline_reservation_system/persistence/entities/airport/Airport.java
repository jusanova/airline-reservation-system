package com.learning.airline_reservation_system.persistence.entities.airport;

import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import com.learning.airline_reservation_system.persistence.entities.city.City;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Airport extends Auditable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "airport_id")
    private Long id;

    @Column(name = "airport_name", nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String iata;

    @Column(nullable = false, unique = true)
    private String icao;

    @ManyToOne
    @JoinColumn(name = "city_id", nullable = false)
    private City city;
}