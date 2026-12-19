package com.learning.airline_reservation_system.persistence.entities.passenger;

import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter @Setter
@EqualsAndHashCode(callSuper = false)
public class Passenger extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "passenger_id")
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstname;

    @Column(name = "last_name", nullable = false)
    private String lastname;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @ManyToOne
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @Column(nullable = false)
    private String passportNumber;

    @Column(name = "document_expiry")
    private LocalDate documentExpDate;
}