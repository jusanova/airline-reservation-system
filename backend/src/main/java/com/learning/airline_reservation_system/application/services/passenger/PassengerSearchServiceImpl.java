package com.learning.airline_reservation_system.application.services.passenger;

import com.learning.airline_reservation_system.persistence.entities.passenger.Gender;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import com.learning.airline_reservation_system.persistence.repositories.PassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PassengerSearchServiceImpl implements PassengerSearchService {

    private final PassengerRepository passengerRepository;



    @Override
    public List<Passenger> search(String firstname, String lastname, String gender, Long countryId,
                                  String passportNumber) {

        firstname = validateInput(firstname);
        lastname = validateInput(lastname);
        gender = validateInput(gender);
        passportNumber = validateInput(passportNumber);

        if (firstname != null && lastname != null) {
            return findPassengerByFirstNameAndLastName(firstname, lastname);
        }

        if (firstname != null) {
            return findPassengerByFirstName(firstname);
        }

        if (lastname != null) {
            return findPassengerByLastName(lastname);
        }

        if (gender != null) {
            return findPassengerByGender(gender);
        }

        if (countryId != null) {
            return findPassengerByCountry(countryId);
        }

        if (passportNumber != null) {
            return findPassengerByPassportNumber(passportNumber);
        }

        return List.of();
    }

    @Override
    public List<Passenger> search(String passportNumber) {
        validateInput(passportNumber);
        return findPassengerByPassportNumber(passportNumber);
    }

    private List<Passenger> findPassengerByFirstNameAndLastName(String firstname, String lastname) {
        return passengerRepository.findByFirstnameIgnoreCaseAndLastnameIgnoreCase(firstname, lastname);
    }

    private List<Passenger> findPassengerByFirstName(String firstname) {
        return passengerRepository.findByFirstnameIgnoreCase(firstname);
    }

    private List<Passenger> findPassengerByLastName(String lastname) {
        return passengerRepository.findByLastnameIgnoreCase(lastname);

    }

    private List<Passenger> findPassengerByGender(String gender) {
        try {
            return passengerRepository.findByGender(Gender.fromString(gender));
        } catch (IllegalArgumentException e) {
            return new ArrayList<>();
        }
    }

    private List<Passenger> findPassengerByCountry(Long countryId) {
        return passengerRepository.findByCountryId(countryId);
    }

    private List<Passenger> findPassengerByPassportNumber(String passportNumber) {
        return passengerRepository.findByPassportNumber(passportNumber)
                .stream().toList();
    }

    private String validateInput(String input) {
        return (input != null && !input.isBlank()) ? input.trim() : null;
    }
}
