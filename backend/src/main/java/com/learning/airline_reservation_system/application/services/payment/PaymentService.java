package com.learning.airline_reservation_system.application.services.payment;

import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.PaymentMapper;
import com.learning.airline_reservation_system.application.services.booking.BookingValidationService;
import com.learning.airline_reservation_system.application.services.payment.publishers.BookingPaymentEventPublisher;
import com.learning.airline_reservation_system.persistence.dtos.payment.CreatePaymentRequest;
import com.learning.airline_reservation_system.persistence.dtos.payment.PaymentDTO;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.payment.Payment;
import com.learning.airline_reservation_system.persistence.entities.payment.PaymentStatus;
import com.learning.airline_reservation_system.persistence.repositories.BookingRepository;
import com.learning.airline_reservation_system.persistence.repositories.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final String PAYMENT_NOT_FOUND = "Payment not found";
    private static final String BOOKING_NOT_FOUND = "Booking not found";

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    private final BookingValidationService bookingValidationService;
    private final BookingPaymentEventPublisher events;

    private final PaymentMapper mapper;
    private final PaymentSearchService paymentSearchService;


    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PAYMENT_NOT_FOUND));

        return mapper.toDTO(payment);
    }

    public List<PaymentDTO> search(UUID bookingId) {
        return paymentSearchService.search(bookingId)
                .stream().map(mapper::toDTO)
                .toList();
    }

    @Transactional
    public PaymentDTO initiatePayment(UUID bookingId, CreatePaymentRequest request) {
        Payment payment = createAndCharge(bookingId, request);
        paymentRepository.save(payment);
        events.publishInitiatedPayment(payment);
        return mapper.toDTO(payment);
    }


    private Payment createAndCharge(UUID bookingId, CreatePaymentRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(BOOKING_NOT_FOUND));

        bookingValidationService.assertBookingIsPending(booking);
        bookingValidationService.assertBookingContainsItems(booking.getBookingItems());

        BigDecimal total = booking.calculateTotal();
        bookingValidationService.assertBookingTotalGreaterThenZero(total);

        Payment payment = mapper.toEntity(request);
        payment.setBooking(booking);
        payment.setAmount(total);
        payment.setStatus(PaymentStatus.INITIATED);
        payment.setTransactionRef(UUID.randomUUID().toString());
        payment.setStatus(PaymentStatus.CAPTURED);
        return payment;
    }
}
