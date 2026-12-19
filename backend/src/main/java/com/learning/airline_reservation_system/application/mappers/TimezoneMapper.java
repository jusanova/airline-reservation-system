package com.learning.airline_reservation_system.application.mappers;

import com.learning.airline_reservation_system.persistence.dtos.timezone.CreateTimezoneRequest;
import com.learning.airline_reservation_system.persistence.dtos.timezone.TimezoneDTO;
import com.learning.airline_reservation_system.persistence.dtos.timezone.UpdateTimezoneRequest;
import com.learning.airline_reservation_system.persistence.entities.timezone.Timezone;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TimezoneMapper {

    TimezoneDTO toDto(Timezone timezone);

    Timezone createEntity(CreateTimezoneRequest request);

    void updateEntity(UpdateTimezoneRequest request, @MappingTarget Timezone timezone);
}
