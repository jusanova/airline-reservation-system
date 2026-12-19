package com.learning.airline_reservation_system.persistence.entities.airline;

import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Airline extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "airline_id")
    private Long id;

    @Column(name = "airline_name", nullable = false)
    private String name;

    private String alias;

    @Column(unique = true)
    private String iata;

    @Column(unique = true)
    private String icao;

    private String callsign;

    private String contactInfo;

    @ManyToOne
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;
}