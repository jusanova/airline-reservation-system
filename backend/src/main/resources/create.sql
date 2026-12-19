DROP TABLE IF EXISTS payment CASCADE;
DROP TABLE IF EXISTS booking_item CASCADE;
DROP TABLE IF EXISTS booking CASCADE;
DROP TABLE IF EXISTS passenger CASCADE;
DROP TABLE IF EXISTS flight CASCADE;
DROP TABLE IF EXISTS route CASCADE;
DROP TABLE IF EXISTS aircraft CASCADE;
DROP TABLE IF EXISTS airline CASCADE;
DROP TABLE IF EXISTS airport CASCADE;
DROP TABLE IF EXISTS timezone CASCADE;
DROP TABLE IF EXISTS city CASCADE;
DROP TABLE IF EXISTS country CASCADE;

CREATE TABLE country (
    country_id   BIGSERIAL   PRIMARY KEY,
    country      VARCHAR(64) NOT NULL,
    country_code VARCHAR(2)  NOT NULL UNIQUE,
    created_at   TIMESTAMP   DEFAULT NOW(),
    updated_at   TIMESTAMP   NULL,
    CHECK (country_code = UPPER(country_code)),
    CHECK (char_length(country_code) = 2)
);

CREATE TABLE timezone (
    timezone_id        BIGSERIAL   PRIMARY KEY,
    tz_name            VARCHAR(64) NOT NULL UNIQUE,
    utc_offset_minutes SMALLINT    NOT NULL,
    created_at         TIMESTAMP   DEFAULT NOW(),
    updated_at         TIMESTAMP   NULL
);

CREATE TABLE city (
    city_id     BIGSERIAL   PRIMARY KEY,
    city        VARCHAR(64) NOT NULL,
    city_code   VARCHAR(3)  NOT NULL UNIQUE,
    country_id  BIGINT      NOT NULL REFERENCES country(country_id),
    timezone_id BIGINT      NOT NULL REFERENCES timezone(timezone_id),
    created_at  TIMESTAMP   DEFAULT NOW(),
    updated_at  TIMESTAMP   NULL,
    CHECK (city_code = UPPER(city_code)),
    CHECK (char_length(city_code) = 3)
);

CREATE TABLE airport (
    airport_id   BIGSERIAL   PRIMARY KEY,
    airport_name VARCHAR(64) NOT NULL,
    iata         CHAR(3)     NOT NULL UNIQUE,
    icao         CHAR(4)     NOT NULL UNIQUE,
    city_id      BIGINT      NOT NULL REFERENCES city(city_id),
    created_at   TIMESTAMP   DEFAULT NOW(),
    updated_at   TIMESTAMP   NULL,
    CHECK (iata = UPPER(iata)),
    CHECK (icao = UPPER(icao))
);

CREATE TABLE airline (
    airline_id   BIGSERIAL   PRIMARY KEY,
    airline_name VARCHAR(64) NOT NULL,
    "alias"      TEXT,
    iata         VARCHAR(2) UNIQUE,
    icao         VARCHAR(3) UNIQUE,
    callsign     VARCHAR(32),
    contact_info TEXT,
    country_id   BIGINT      NOT NULL REFERENCES country(country_id),
    created_at   TIMESTAMP   DEFAULT NOW(),
    updated_at   TIMESTAMP   NULL,
    CHECK (iata IS NULL OR iata = UPPER(iata)),
    CHECK (icao IS NULL OR icao = UPPER(icao))
);

CREATE TABLE aircraft (
    aircraft_id   BIGSERIAL   PRIMARY KEY,
    model         VARCHAR(64) NOT NULL,
    manufacturer  VARCHAR(64) NOT NULL,
    capacity      INT         NOT NULL,
    created_at    TIMESTAMP   DEFAULT NOW(),
    updated_at    TIMESTAMP   NULL,
    CHECK (capacity > 0)
);

CREATE TABLE route (
    route_id               BIGSERIAL PRIMARY KEY,
    origin_airport_id      BIGINT    NOT NULL REFERENCES airport(airport_id),
    destination_airport_id BIGINT    NOT NULL REFERENCES airport(airport_id),
    stops                  INT       NOT NULL DEFAULT 0,
    route_code             VARCHAR(20) NOT NULL UNIQUE,
    created_at             TIMESTAMP DEFAULT NOW(),
    updated_at             TIMESTAMP NULL,
    CHECK (origin_airport_id <> destination_airport_id),
    CHECK (stops >= 0)
);

CREATE TABLE passenger (
    passenger_id    BIGSERIAL   PRIMARY KEY,
    first_name      VARCHAR(64) NOT NULL,
    last_name       VARCHAR(64) NOT NULL,
    date_of_birth   DATE,
    gender          VARCHAR(16) NOT NULL CHECK(gender IN('MALE', 'FEMALE', 'NONE')),
    country_id      BIGINT NOT NULL REFERENCES country(country_id),
    passport_number VARCHAR(32) NOT NULL UNIQUE,
    document_expiry DATE NOT NULL,
    created_at      TIMESTAMP   DEFAULT NOW(),
    updated_at      TIMESTAMP   NULL
);

CREATE TABLE flight (
    flight_id       BIGSERIAL PRIMARY KEY,
    flight_number   VARCHAR(16) NOT NULL,
    route_id        BIGINT      NOT NULL REFERENCES route(route_id),
    airline_id      BIGINT      NOT NULL REFERENCES airline(airline_id),
    aircraft_id     BIGINT      NOT NULL REFERENCES aircraft(aircraft_id),
    departure_time  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    arrival_time    TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    price           DECIMAL(7,2) NOT NULL CHECK (price > 0),
    available_seats INT          NOT NULL CHECK (available_seats >= 0),
    status          VARCHAR(16)  NOT NULL CHECK (status IN ('SCHEDULED', 'DELAYED', 'CANCELED', 'COMPLETED')),
    created_at      TIMESTAMP    DEFAULT NOW(),
    updated_at      TIMESTAMP    NULL,
    CONSTRAINT uq_flight_unique UNIQUE (airline_id, flight_number, departure_time, route_id)
);

CREATE TABLE booking (
    booking_id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status       VARCHAR(16) NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELED', 'COMPLETED')),
    created_at   TIMESTAMP DEFAULT NOW() NOT NULL,
    updated_at   TIMESTAMP NULL
);

CREATE TABLE booking_item (
    booking_item_id BIGSERIAL PRIMARY KEY,
    booking_id      UUID   NOT NULL REFERENCES booking(booking_id) ON DELETE CASCADE,
    flight_id       BIGINT NOT NULL REFERENCES flight(flight_id),
    passenger_id    BIGINT NOT NULL REFERENCES passenger(passenger_id),
    ticket_number   VARCHAR(32) UNIQUE,
    price           NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (price >= 0),
    currency        CHAR(3) NOT NULL,
    CONSTRAINT booking_item_unique UNIQUE (booking_id, flight_id, passenger_id)
);

CREATE TABLE payment (
    payment_id BIGSERIAL PRIMARY KEY,
    booking_id UUID NOT NULL REFERENCES booking(booking_id) ON DELETE CASCADE,
    amount     NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (amount >= 0),
    currency   CHAR(3) NOT NULL,
    status     VARCHAR(32) NOT NULL CHECK (status IN ('INITIATED','AUTHORIZED','CAPTURED','FAILED','REFUNDED')),
    provider VARCHAR(32) NOT NULL CHECK (provider IN ('STRIPE','PAYPAL','BANK_CARD')),
    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT NOW() NOT NULL
);