package com.learning.airline_reservation_system.web.controllers;

import com.learning.airline_reservation_system.application.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                ex.getMessage()
        );
    }


    @ExceptionHandler(ResourceAlreadyExists.class)
    public ResponseEntity<Map<String, Object>> handleResourceAlreadyExists(ResourceAlreadyExists ex) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Resource already exists",
                ex.getMessage()
        );
    }

    @ExceptionHandler(PassengerConflictException.class)
    public ResponseEntity<Map<String, Object>> handlePassengerConflict(PassengerConflictException ex) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Passenger identity conflict",
                ex.getMessage()
        );
    }


    @ExceptionHandler(SameOriginAndDestinationException.class)
    public ResponseEntity<Map<String, Object>> handleSameOriginAndDestination(SameOriginAndDestinationException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid route",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidDepartureArrivalTime.class)
    public ResponseEntity<Map<String, Object>> handleInvalidDepartureArrivalTime(InvalidDepartureArrivalTime ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid flight time",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidDateFormatException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidDateFormat(InvalidDateFormatException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid date format",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateBookingItemException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateBookingItem(DuplicateBookingItemException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Duplicate booking item",
                ex.getMessage()
        );
    }

    @ExceptionHandler(NoSeatsAvailableException.class)
    public ResponseEntity<Map<String, Object>> handleNoSeatsAvailable(NoSeatsAvailableException ex) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Flight is full",
                ex.getMessage()
        );
    }

    @ExceptionHandler(StatusInvalidException.class)
    public ResponseEntity<Map<String, Object>> handleStatusInvalid(StatusInvalidException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid booking status",
                ex.getMessage()
        );
    }

    @ExceptionHandler(EmptyBookingException.class)
    public ResponseEntity<Map<String, Object>> handleEmptyBooking(EmptyBookingException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Booking is empty",
                ex.getMessage()
        );
    }

    @ExceptionHandler(BookingTotalNotPositiveException.class)
    public ResponseEntity<Map<String, Object>> handleBookingTotalNotPositive(BookingTotalNotPositiveException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid booking total",
                "Booking total must be greater than zero"
        );
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation failed");
        body.put("message", fieldErrors);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred"
        );
    }

    @ExceptionHandler(InvalidFlightSearchDateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidFlightSearchDate(InvalidFlightSearchDateException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid flight search date",
                ex.getMessage()
        );
    }


    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String error,
            String message
    ) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);

        return new ResponseEntity<>(body, status);
    }
}
