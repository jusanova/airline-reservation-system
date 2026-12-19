package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.application.services.payment.PaymentService;
import com.learning.airline_reservation_system.persistence.dtos.payment.PaymentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long paymentId) {
        return ResponseEntity.ok(service.getPaymentById(paymentId));
    }

    @GetMapping
    public ResponseEntity<List<PaymentDTO>> search(
            @RequestParam(required = false, name = "bookingId") UUID bookingId
    ) {
        return ResponseEntity.ok(service.search(bookingId));
    }
}
