package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.documents.FlightSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface FlightSearchRepository extends ElasticsearchRepository<FlightSearchDocument, Long> {
}
