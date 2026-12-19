package com.learning.airline_reservation_system.persistence.entities.booking;

import com.learning.airline_reservation_system.persistence.entities.currency.Currency;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Entity
@Getter @Setter
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @Column(nullable = false, unique = true)
    private String ticketNumber;

    @Column(nullable = false)
    private BigDecimal price = BigDecimal.ZERO;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private Currency currency = Currency.EUR;

    public BigDecimal calculatePrice() {
        if (flight == null || flight.getPrice() == null) {
            price = BigDecimal.ZERO;
        } else {
            price = flight.getPrice();
        }
        return price;
    }

    public void generateTicketNumber() {
        if (this.ticketNumber == null) {
            String airlineCode = flight.getAirline().getIcao();
            String prefix = (airlineCode == null || airlineCode.isBlank())
                    ? "000"
                    : airlineCode;

            String serial = String.format("%010d", ThreadLocalRandom.current().nextLong(1_000_000_0000L));
            ticketNumber = prefix + "-" + serial;
        }
    }
}
