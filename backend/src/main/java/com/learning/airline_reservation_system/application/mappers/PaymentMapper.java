package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.payment.CreatePaymentRequest;
import com.learning.airline_reservation_system.persistence.dtos.payment.PaymentDTO;
import com.learning.airline_reservation_system.persistence.entities.payment.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "bookingId", source = "booking.id")
    @Mapping(target = "bookingStatus", source = "booking.status")
    PaymentDTO toDTO(Payment payment);

    Payment toEntity(CreatePaymentRequest request);
}
