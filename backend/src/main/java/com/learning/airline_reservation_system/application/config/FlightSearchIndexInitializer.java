package com.learning.airline_reservation_system.application.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import com.learning.airline_reservation_system.application.mappers.flight.FlightSearchMapper;
import com.learning.airline_reservation_system.persistence.documents.FlightSearchDocument;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static com.learning.airline_reservation_system.application.services.flight.events.listeners.FlightSearchEventHandler.INDEX;

/**
 * On startup, creates the "flights" search index (mapping from elasticsearch/flights-index.json)
 * and fills it from the flight table — but only if the index does not exist yet,
 * so an existing index is never touched. To rebuild it, delete the index and restart:
 * curl -X DELETE localhost:9200/flights
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchIndexInitializer implements ApplicationRunner {

    private final ElasticsearchClient client;
    private final FlightRepository flightRepository;
    private final FlightSearchMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public void run(ApplicationArguments args) throws IOException {
        if (client.indices().exists(e -> e.index(INDEX)).value()) {
            log.info("Search index '{}' already exists, skipping initial load", INDEX);
            return;
        }

        try (InputStream mapping = new ClassPathResource("elasticsearch/flights-index.json").getInputStream()) {
            client.indices().create(c -> c.index(INDEX).withJson(mapping));
        }

        List<Flight> flights = flightRepository.findAll();
        if (flights.isEmpty()) {
            log.warn("Search index '{}' created, but the flight table is empty", INDEX);
            return;
        }

        BulkRequest.Builder bulk = new BulkRequest.Builder().refresh(co.elastic.clients.elasticsearch._types.Refresh.True);
        for (Flight flight : flights) {
            FlightSearchDocument doc = mapper.toDocument(flight);
            bulk.operations(op -> op.index(i -> i.index(INDEX).id(String.valueOf(doc.getId())).document(doc)));
        }

        BulkResponse response = client.bulk(bulk.build());
        if (response.errors()) {
            response.items().stream()
                    .filter(item -> item.error() != null)
                    .limit(5)
                    .forEach(item -> log.error("Indexing flight {} failed: {}", item.id(), item.error().reason()));
            throw new IllegalStateException("Initial load of search index '" + INDEX + "' had errors");
        }
        log.info("Search index '{}' created with {} flights", INDEX, flights.size());
    }
}
