package com.learning.airline_reservation_system.application.services.payment;

import com.learning.airline_reservation_system.persistence.entities.payment.Payment;
import com.learning.airline_reservation_system.persistence.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentSearchServiceImpl implements PaymentSearchService {

    private final PaymentRepository paymentRepository;

    @Override
    public List<Payment> search(UUID bookingId) {

        if (bookingId != null) {
            return findPaymentByBookingId(bookingId);
        }

        return List.of();
    }

    private List<Payment> findPaymentByBookingId(UUID bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }
}
