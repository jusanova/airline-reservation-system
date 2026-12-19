package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.passenger.CreatePassengerRequest;
import com.learning.airline_reservation_system.persistence.dtos.passenger.PassengerDTO;
import com.learning.airline_reservation_system.persistence.dtos.passenger.UpdatePassengerRequest;
import com.learning.airline_reservation_system.persistence.entities.passenger.Gender;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface PassengerMapper {

    @Mapping(target = "countryId", source = "country.id")
    PassengerDTO toDto(Passenger passenger);

    @Mapping(target = "gender", qualifiedByName = "mapGender")
    Passenger createEntity(CreatePassengerRequest request);

    @Mapping(target = "gender", qualifiedByName = "mapGender")
    void updateEntity(UpdatePassengerRequest request, @MappingTarget Passenger passenger);

    @Named("mapGender")
    default Gender mapGender(String gender) {
        return Gender.fromString(gender);
    }
}
