package com.learning.airline_reservation_system.persistence.entities.passenger;

public enum Gender {
    MALE,
    FEMALE,
    NONE;

    public static Gender fromString(String value) {
        if (value == null) {
            return NONE;
        }
        return Gender.valueOf(value.toUpperCase());
    }
}
