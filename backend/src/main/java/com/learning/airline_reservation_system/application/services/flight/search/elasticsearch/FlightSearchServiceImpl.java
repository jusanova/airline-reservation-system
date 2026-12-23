package com.learning.airline_reservation_system.application.services.flight.search.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.DateRangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.learning.airline_reservation_system.application.exceptions.InvalidFlightSearchDateException;
import com.learning.airline_reservation_system.application.services.flight.search.FlightSearchService;
import com.learning.airline_reservation_system.persistence.documents.FlightSearchDocument;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightSearchItemDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.FlightSearchResultDTO;
import com.learning.airline_reservation_system.persistence.dtos.flight.RoundTripResultDTO;
import com.learning.airline_reservation_system.application.mappers.flight.FlightSearchMapper;
import com.learning.airline_reservation_system.application.services.flight.location.LocationResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.aggregations.CalendarInterval;
import co.elastic.clients.elasticsearch._types.aggregations.DateHistogramBucket;


@Service
@RequiredArgsConstructor
public class FlightSearchServiceImpl implements FlightSearchService {

    private static final String INDEX = "flights";

    private final LocationResolver locationResolver;
    private final FlightSearchMapper flightSearchMapper;
    private final ElasticsearchClient client;
    private static final DateTimeFormatter ES_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    @Override
    public FlightSearchResultDTO searchOneWay(String origin,
                                              String destination,
                                              LocalDate depart) {

        if (depart == null) {
            throw new InvalidFlightSearchDateException("Departure date is required.");
        }

        LocalDate today = LocalDate.now();
        if (depart.isBefore(today)) {
            throw InvalidFlightSearchDateException.pastDate(depart);
        }

        // Resolve origin/destination into airport codes
        List<String> origins = locationResolver.resolveToAirportCodes(origin);
        List<String> destinations = locationResolver.resolveToAirportCodes(destination);

        // Build date range for the whole day
        LocalDateTime from = depart.atStartOfDay();
        LocalDateTime to = depart.plusDays(1).atStartOfDay();

        String fromStr = from.format(ES_DATE_TIME);
        String toStr   = to.format(ES_DATE_TIME);

        // Convert to FieldValue list for terms query
        List<FieldValue> originValues = origins.stream()
                .map(FieldValue::of)
                .toList();

        List<FieldValue> destinationValues = destinations.stream()
                .map(FieldValue::of)
                .toList();

        // Execute ES search

        DateRangeQuery dateRange = DateRangeQuery.of(r -> r
                .field("departureTime")
                .gte(fromStr)
                .lt(toStr)
        );

        RangeQuery rangeQuery = RangeQuery.of(r -> r.date(dateRange));

        SearchResponse<FlightSearchDocument> response = null;
        try {
            response = client.search(s -> s
                            .index(INDEX)
                            .query(q -> q.bool(b -> b
                                    .must(m -> m.terms(t -> t
                                            .field("originAirportCode")
                                            .terms(v -> v.value(originValues))
                                    ))
                                    .must(m -> m.terms(t -> t
                                            .field("destinationAirportCode")
                                            .terms(v -> v.value(destinationValues))
                                    ))
                                    .must(m -> m.range(rangeQuery))
                                    // sold-out flights are not offered
                                    .filter(f -> f.range(r -> r.number(n -> n
                                            .field("availableSeats")
                                            .gt(0.0)
                                    )))
                            )),
                    FlightSearchDocument.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Map hits -> DTOs
        List<FlightSearchItemDTO> items = response.hits().hits().stream()
                .map(Hit::source)
                .filter(Objects::nonNull)
                .map(flightSearchMapper::toResultDto)
                .toList();

        return new FlightSearchResultDTO(items);
    }

    @Override
    public RoundTripResultDTO searchRoundTrip(String origin,
                                              String destination,
                                              LocalDate depart,
                                              LocalDate ret) {


        if (depart == null) {
            throw new InvalidFlightSearchDateException("Departure date is required.");
        }
        if (ret == null) {
            throw new InvalidFlightSearchDateException("Return date is required.");
        }

        LocalDate today = LocalDate.now();

        if (depart.isBefore(today)) {
            throw InvalidFlightSearchDateException.pastDate(depart);
        }
        if (ret.isBefore(today)) {
            throw InvalidFlightSearchDateException.pastDate(ret);
        }

        if (ret.isBefore(depart)) {
            throw InvalidFlightSearchDateException.returnBeforeDeparture(depart, ret);
        }

        List<FlightSearchItemDTO> outbound =
                searchOneWay(origin, destination, depart).flights();

        List<FlightSearchItemDTO> inbound =
                searchOneWay(destination, origin, ret).flights();

        return new RoundTripResultDTO(outbound, inbound);
    }

    @Override
    public List<LocalDate> findAvailableDates(String origin, String destination) {
        List<FieldValue> originValues = locationResolver.resolveToAirportCodes(origin).stream()
                .map(FieldValue::of)
                .toList();
        List<FieldValue> destinationValues = locationResolver.resolveToAirportCodes(destination).stream()
                .map(FieldValue::of)
                .toList();

        String fromStr = LocalDate.now().atStartOfDay().format(ES_DATE_TIME);

        SearchResponse<Void> response;
        try {
            response = client.search(s -> s
                            .index(INDEX)
                            .size(0)
                            .query(q -> q.bool(b -> b
                                    .filter(f -> f.terms(t -> t
                                            .field("originAirportCode")
                                            .terms(v -> v.value(originValues))
                                    ))
                                    .filter(f -> f.terms(t -> t
                                            .field("destinationAirportCode")
                                            .terms(v -> v.value(destinationValues))
                                    ))
                                    .filter(f -> f.range(r -> r.date(d -> d
                                            .field("departureTime")
                                            .gte(fromStr)
                                    )))
                                    .filter(f -> f.range(r -> r.number(n -> n
                                            .field("availableSeats")
                                            .gt(0.0)
                                    )))
                            ))
                            .aggregations("dates", a -> a.dateHistogram(h -> h
                                    .field("departureTime")
                                    .calendarInterval(CalendarInterval.Day)
                                    .format("yyyy-MM-dd")
                                    .minDocCount(1)
                            )),
                    Void.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return response.aggregations().get("dates").dateHistogram().buckets().array().stream()
                .map(DateHistogramBucket::keyAsString)
                .filter(Objects::nonNull)
                .map(LocalDate::parse)
                .toList();
    }
}
