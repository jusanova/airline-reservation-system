package com.learning.airline_reservation_system.application.services.flight.events.listeners;

import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import com.learning.airline_reservation_system.persistence.repositories.FlightSearchRepository;
import com.learning.airline_reservation_system.application.mappers.flight.FlightSearchMapper;
import com.learning.airline_reservation_system.application.services.flight.events.FlightCreatedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightDeletedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class FlightSearchEventHandler {

    private final FlightRepository flightRepository;
    private final FlightSearchRepository searchRepository;
    private final FlightSearchMapper mapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCreated(FlightCreatedEvent event) {
        Flight flight = flightRepository.findById(event.flightId()).orElseThrow();
        searchRepository.save(mapper.toDocument(flight));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUpdated(FlightUpdatedEvent event) {
        Flight flight = flightRepository.findById(event.flightId()).orElseThrow();
        searchRepository.save(mapper.toDocument(flight));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleDeleted(FlightDeletedEvent event) {
        searchRepository.deleteById(event.flightId());
    }
}
