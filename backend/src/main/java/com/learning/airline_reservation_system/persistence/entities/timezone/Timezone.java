package com.learning.airline_reservation_system.persistence.entities.timezone;

import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Timezone extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "timezone_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private String tzName;

    @Column(nullable = false)
    private Short utcOffsetMinutes;
}

