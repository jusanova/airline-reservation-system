package com.learning.airline_reservation_system.application.services.payment.publishers;

import com.learning.airline_reservation_system.application.services.payment.events.PaymentCapturedEvent;
import com.learning.airline_reservation_system.persistence.entities.payment.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingPaymentEventPublisher {

    private final ApplicationEventPublisher publisher;

    public void publishInitiatedPayment(Payment payment) {
        publisher.publishEvent(new PaymentCapturedEvent(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getAmount(),
                payment.getCurrency().name(),
                payment.getTransactionRef()
        ));
    }
}
