package com.learning.airline_reservation_system.application.services.payment;

import com.learning.airline_reservation_system.persistence.entities.payment.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentSearchService {

    List<Payment> search(UUID bookingId);
}
