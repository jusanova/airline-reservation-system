package com.learning.airline_reservation_system.application.services.flight.events.publishers;

import com.learning.airline_reservation_system.application.services.flight.events.FlightCreatedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightDeletedEvent;
import com.learning.airline_reservation_system.application.services.flight.events.FlightUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FlightEventPublisher {

    private final ApplicationEventPublisher publisher;

    public void publishCreated(Long id) {
        publisher.publishEvent(new FlightCreatedEvent(id));
    }

    public void publishUpdated(Long id) {
        publisher.publishEvent(new FlightUpdatedEvent(id));
    }

    public void publishDeleted(Long id) {
        publisher.publishEvent(new FlightDeletedEvent(id));
    }
}
