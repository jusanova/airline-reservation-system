package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.aircraft.AircraftDTO;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.CreateAircraftRequest;
import com.learning.airline_reservation_system.persistence.dtos.aircraft.UpdateAircraftRequest;
import com.learning.airline_reservation_system.persistence.entities.aircraft.Aircraft;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AircraftMapper {

    AircraftDTO toDto(Aircraft aircraft);

    Aircraft createEntityFromDto(CreateAircraftRequest request);

    void updateEntityFromDto(UpdateAircraftRequest request, @MappingTarget Aircraft aircraft);
}
