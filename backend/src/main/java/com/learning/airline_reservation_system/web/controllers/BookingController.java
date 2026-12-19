package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.application.services.booking.BookingService;
import com.learning.airline_reservation_system.application.services.payment.PaymentService;
import com.learning.airline_reservation_system.persistence.dtos.booking.*;
import com.learning.airline_reservation_system.persistence.dtos.booking.*;
import com.learning.airline_reservation_system.persistence.dtos.payment.CreatePaymentRequest;
import com.learning.airline_reservation_system.persistence.dtos.payment.PaymentDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final PaymentService paymentService;


    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDTO> getBookingById(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }


    @PostMapping
    public ResponseEntity<BookingDTO> createBooking(UriComponentsBuilder uriBuilder) {

        BookingDTO bookingDto = bookingService.createBooking();

        var uri = uriBuilder
                .path("/bookings/{bookingId}")
                .buildAndExpand(bookingDto.id())
                .toUri();

        return ResponseEntity
                .created(uri)
                .body(bookingDto);
    }


    @PostMapping("/{bookingId}/items")
    public ResponseEntity<BookingItemDTO> addItemToBooking(
            @PathVariable UUID bookingId,
            @RequestBody @Valid CreateBookingItemRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        BookingItemDTO bookingItemDTO = bookingService.addItemToBooking(bookingId, request);

        var uri = uriBuilder
                .path("/bookings/{bookingId}/items")
                .buildAndExpand(bookingId)
                .toUri();

        return ResponseEntity
                .created(uri)
                .body(bookingItemDTO);
    }

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<PaymentDTO> initiatePayment(
            @PathVariable UUID bookingId,
            @RequestBody @Valid CreatePaymentRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        PaymentDTO paymentDTO = paymentService.initiatePayment(bookingId, request);
        var uri = uriBuilder.path("/bookings/{bookingId}/payments")
                .buildAndExpand(bookingId)
                .toUri();

        return ResponseEntity.created(uri).body(paymentDTO);
    }

    @PutMapping("/{bookingId}/items/{itemId}")
    public ResponseEntity<BookingItemDTO> updateBookingItem(
            @PathVariable UUID bookingId,
            @PathVariable Long itemId,
            @RequestBody @Valid UpdateBookingItemRequest request
    ) {
        return ResponseEntity.ok(bookingService.updateBookingItem(bookingId, itemId, request));
    }


    @PutMapping("/{bookingId}/items/{itemId}/passenger")
    public ResponseEntity<BookingItemDTO> changePassenger(
            @PathVariable UUID bookingId,
            @PathVariable Long itemId,
            @RequestBody @Valid ChangePassengerRequest request
    ) {
        return ResponseEntity.ok(
                bookingService.changePassenger(bookingId, itemId, request.passengerId())
        );
    }


    @PutMapping("/{bookingId}/items/{itemId}/flight")
    public ResponseEntity<BookingItemDTO> changeFlight(
            @PathVariable UUID bookingId,
            @PathVariable Long itemId,
            @RequestBody @Valid ChangeFlightRequest request
    ) {
        return ResponseEntity.ok(
                bookingService.changeFlight(bookingId, itemId, request.flightId())
        );
    }


    @DeleteMapping("/{bookingId}/items/{itemId}")
    public ResponseEntity<Void> removeItemFromBooking(
            @PathVariable UUID bookingId,
            @PathVariable Long itemId
    ) {
        bookingService.removeItemFromBooking(bookingId, itemId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(@PathVariable UUID bookingId) {
        bookingService.deleteBooking(bookingId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{bookingId}/items")
    public ResponseEntity<Void> clearItems(@PathVariable UUID bookingId) {
        bookingService.clearBooking(bookingId);
        return ResponseEntity.noContent().build();
    }
}
