package com.learning.airline_reservation_system.application.services.passenger;

import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;

import java.util.List;

public interface PassengerSearchService {

    List<Passenger> search(String firstname, String lastname, String gender, Long countryId, String passportNumber);

    List<Passenger> search(String passportNumber);
}

