package com.learning.airline_reservation_system.persistence.repositories;

import com.learning.airline_reservation_system.persistence.entities.passenger.Gender;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    boolean existsByPassportNumber(String passportNumber);

    Optional<Passenger> findByPassportNumber(String passportNumber);

    List<Passenger> findByLastnameIgnoreCase(String lastname);

    List<Passenger> findByFirstnameIgnoreCase(String firstname);

    List<Passenger> findByGender(Gender gender);

    List<Passenger> findByCountryId(Long countryId);

    List<Passenger> findByFirstnameIgnoreCaseAndLastnameIgnoreCase(String firstname, String lastname);
}
