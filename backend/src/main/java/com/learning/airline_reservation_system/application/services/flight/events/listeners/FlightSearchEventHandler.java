package com.learning.airline_reservation_system.application.services.flight.events.listeners;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.learning.airline_reservation_system.application.mappers.flight.FlightSearchMapper;
import com.learning.airline_reservation_system.application.services.flight.events.FlightCreatedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightDeletedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightUpdatedEvent;
import com.learning.airline_reservation_system.persistence.documents.FlightSearchDocument;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.IOException;

/**
 * Keeps the Elasticsearch "flights" index in sync with the database.
 * Uses the Jackson-based ElasticsearchClient so @JsonFormat date patterns match the index mapping
 * (the Spring Data repository ignores @JsonFormat and would write ISO dates the mapping rejects).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchEventHandler {

    public static final String INDEX = "flights";

    private final FlightRepository flightRepository;
    private final FlightSearchMapper mapper;
    private final ElasticsearchClient client;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCreated(FlightCreatedEvent event) {
        reindex(event.flightId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUpdated(FlightUpdatedEvent event) {
        reindex(event.flightId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleDeleted(FlightDeletedEvent event) {
        try {
            client.delete(d -> d.index(INDEX).id(String.valueOf(event.flightId())));
        } catch (IOException e) {
            log.error("Could not remove flight {} from the search index", event.flightId(), e);
        }
    }

    private void reindex(Long flightId) {
        flightRepository.findById(flightId).ifPresent(flight -> {
            FlightSearchDocument doc = mapper.toDocument(flight);
            try {
                client.index(i -> i.index(INDEX).id(String.valueOf(doc.getId())).document(doc));
            } catch (IOException e) {
                // The DB change is already committed; log and keep serving rather than failing the request
                log.error("Could not update flight {} in the search index", flightId, e);
            }
        });
    }
}
