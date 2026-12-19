package com.learning.airline_reservation_system.application.services.passenger;

import com.learning.airline_reservation_system.application.exceptions.InvalidInputDataException;
import com.learning.airline_reservation_system.application.exceptions.PassengerConflictException;
import com.learning.airline_reservation_system.persistence.dtos.passenger.CreatePassengerRequest;
import com.learning.airline_reservation_system.persistence.dtos.passenger.PassengerDTO;
import com.learning.airline_reservation_system.persistence.dtos.passenger.UpdatePassengerRequest;
import com.learning.airline_reservation_system.persistence.entities.country.Country;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import com.learning.airline_reservation_system.persistence.repositories.CountryRepository;
import com.learning.airline_reservation_system.persistence.repositories.PassengerRepository;
import com.learning.airline_reservation_system.application.exceptions.ResourceAlreadyExists;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.PassengerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class PassengerService {

    private final static String PASSENGER_NOT_FOUND = "Passenger not found";
    private final static String COUNTRY_NOT_FOUND = "Country not found";

    private final PassengerRepository passengerRepository;
    private final CountryRepository countryRepository;

    private final PassengerSearchService searchService;
    private final PassengerMapper mapper;


    public PassengerDTO getPassengerById(Long id) {
        return mapper.toDto(getPassengerOrThrow(id));
    }

    public List<PassengerDTO> search(String firstname, String lastname, String gender, Long countryId,
                                     String passportNumber) {
        return searchService.search(firstname, lastname, gender, countryId, passportNumber).stream()
                .map(mapper::toDto)
                .toList();
    }


    @Transactional
    public PassengerDTO createPassenger(CreatePassengerRequest request) {

        Optional<Passenger> existingOpt =
                passengerRepository.findByPassportNumber(request.passportNumber());

        if (existingOpt.isPresent()) {
            Passenger existing = existingOpt.get();

            boolean matches =
                    existing.getFirstname().equalsIgnoreCase(request.firstname()) &&
                            existing.getLastname().equalsIgnoreCase(request.lastname()) &&
                            existing.getDateOfBirth().equals(request.dateOfBirth()) &&
                            existing.getGender().name().equalsIgnoreCase(request.gender()) &&
                            existing.getPassportNumber().equals(request.passportNumber()) &&
                            existing.getDocumentExpDate().equals(request.documentExpDate()) &&
                            existing.getCountry().getId().equals(request.countryId());

            if (!matches) {
                throw new PassengerConflictException(
                        "Passenger with passport number '%s' already exists but personal data does not match."
                                .formatted(request.passportNumber())
                );
            }
            return mapper.toDto(existing);
        }
        Country country = getCountryOrThrow(request.countryId());

        Passenger passenger = mapper.createEntity(request);
        passenger.setCountry(country);

        Passenger saved = passengerRepository.save(passenger);
        return mapper.toDto(saved);
    }



    @Transactional
    public PassengerDTO updatePassenger(UpdatePassengerRequest request, Long id) {
        Passenger passenger = getPassengerOrThrow(id);

        if (!passenger.getPassportNumber().equals(request.passportNumber())) {
            validateUniqueField(() -> passengerRepository.findByPassportNumber(request.passportNumber()), id);
        }

        Country country = getCountryOrThrow(request.countryId());
        passenger.setCountry(country);

        mapper.updateEntity(request, passenger);
        return mapper.toDto(passenger);
    }


    @Transactional
    public void deletePassenger(Long id) {
        if (!passengerRepository.existsById(id)) {
            throw new ResourceNotFoundException(PASSENGER_NOT_FOUND);
        }
        passengerRepository.deleteById(id);
    }

    private Passenger getPassengerOrThrow(Long passengerId) {
        return passengerRepository.findById(passengerId)
                .orElseThrow(() -> new ResourceNotFoundException(PASSENGER_NOT_FOUND));
    }

    private Country getCountryOrThrow(Long countryId) {
        return countryRepository.findById(countryId)
                .orElseThrow(() -> new ResourceNotFoundException(COUNTRY_NOT_FOUND));
    }

    private void validateUniqueField(Supplier<Optional<Passenger>> finder, Long id) {
        finder.get().ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResourceAlreadyExists("Passenger already exists with ID: " + existing.getId());
            }
        });
    }
}