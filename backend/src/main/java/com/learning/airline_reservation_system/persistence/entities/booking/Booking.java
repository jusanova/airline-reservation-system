package com.learning.airline_reservation_system.persistence.entities.booking;

import com.learning.airline_reservation_system.persistence.entities.auditable.Auditable;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Getter @Setter
@EqualsAndHashCode(callSuper = false)
public class Booking extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "booking_id")
    private UUID id;

    @CreationTimestamp
    private LocalDateTime bookingDate = LocalDateTime.now();

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @OneToMany(
            mappedBy = "booking",
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    private Set<BookingItem> bookingItems = new HashSet<>();


    public BigDecimal calculateTotal() {
        return this.bookingItems.stream()
                .map(BookingItem::calculatePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addItem(BookingItem item) {
        if (item == null) return;
        bookingItems.add(item);
    }

    public boolean removeItem(Long itemId) {
        if (itemId == null) return false;
        return bookingItems.removeIf(item -> item.getId().equals(itemId));
    }

    public Optional<BookingItem> getItem(Long itemId) {
        if (itemId == null) return Optional.empty();
        return this.bookingItems.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst();
    }

    public void clearItems() {
        bookingItems.clear();
    }

    public void generateTickets() {
        this.bookingItems.forEach(BookingItem::generateTicketNumber);
    }
}
