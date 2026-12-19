package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.booking.BookingDTO;
import com.learning.airline_reservation_system.persistence.dtos.booking.BookingItemDTO;
import com.learning.airline_reservation_system.persistence.dtos.booking.CreateBookingItemRequest;
import com.learning.airline_reservation_system.persistence.dtos.booking.UpdateBookingItemRequest;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {PassengerMapper.class})
public interface BookingMapper {

    @Mapping(target = "total", expression = "java(booking.calculateTotal())")
    @Mapping(target = "items", source = "bookingItems")
    BookingDTO toDto(Booking booking);

    @Mapping(target = "flightNumber", source = "flight.flightNumber")
    @Mapping(target = "bookingId", source = "booking.id")
    @Mapping(target = "firstname", source = "passenger.firstname")
    @Mapping(target = "lastname", source = "passenger.lastname")
    @Mapping(target = "price", expression = "java(bookingItem.calculatePrice())")
    BookingItemDTO toItemDto(BookingItem bookingItem);

    BookingItem createEntity(CreateBookingItemRequest request);

    void updateEntity(UpdateBookingItemRequest request, @MappingTarget BookingItem bookingItem);
}

