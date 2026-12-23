-- Loads the reference/sample data from backend/src/main/resources/data/*.csv.
-- Runs automatically on the first start of the postgres container (see docker-compose.yml),
-- after create.sql. The CSV folder is mounted at /data inside the container.
--
-- Manual alternative (from the repo root, with psql installed):
--   psql -h localhost -U postgres -d airline-reservation-system -f backend/src/main/resources/create.sql
--   then run the \copy variant of each line below.

COPY country   (country_id, country, country_code, created_at, updated_at)
    FROM '/data/country.csv'   WITH (FORMAT csv, HEADER true);
COPY timezone  (timezone_id, tz_name, utc_offset_minutes, created_at, updated_at)
    FROM '/data/timezone.csv'  WITH (FORMAT csv, HEADER true);
COPY city      (city_id, city, city_code, country_id, timezone_id, created_at, updated_at)
    FROM '/data/city.csv'      WITH (FORMAT csv, HEADER true);
COPY airport   (airport_id, airport_name, iata, icao, city_id, created_at, updated_at)
    FROM '/data/airport.csv'   WITH (FORMAT csv, HEADER true);
COPY airline   (airline_id, airline_name, "alias", iata, icao, callsign, contact_info, country_id, created_at, updated_at)
    FROM '/data/airline.csv'   WITH (FORMAT csv, HEADER true, NULL 'NULL');
COPY aircraft  (aircraft_id, model, manufacturer, capacity, created_at, updated_at)
    FROM '/data/aircraft.csv'  WITH (FORMAT csv, HEADER true);
COPY route     (route_id, origin_airport_id, destination_airport_id, stops, route_code, created_at, updated_at)
    FROM '/data/route.csv'     WITH (FORMAT csv, HEADER true);
COPY flight    (flight_id, flight_number, route_id, airline_id, aircraft_id, departure_time, arrival_time, price, available_seats, status, created_at, updated_at)
    FROM '/data/flight.csv'    WITH (FORMAT csv, HEADER true);
COPY passenger (passenger_id, first_name, last_name, date_of_birth, gender, country_id, passport_number, document_expiry, created_at, updated_at)
    FROM '/data/passenger.csv' WITH (FORMAT csv, HEADER true);

-- The CSVs carry explicit ids, so move each sequence past the highest id
-- (otherwise the first INSERT from the app collides with id 1).
SELECT setval(pg_get_serial_sequence('country',   'country_id'),   (SELECT MAX(country_id)   FROM country));
SELECT setval(pg_get_serial_sequence('timezone',  'timezone_id'),  (SELECT MAX(timezone_id)  FROM timezone));
SELECT setval(pg_get_serial_sequence('city',      'city_id'),      (SELECT MAX(city_id)      FROM city));
SELECT setval(pg_get_serial_sequence('airport',   'airport_id'),   (SELECT MAX(airport_id)   FROM airport));
SELECT setval(pg_get_serial_sequence('airline',   'airline_id'),   (SELECT MAX(airline_id)   FROM airline));
SELECT setval(pg_get_serial_sequence('aircraft',  'aircraft_id'),  (SELECT MAX(aircraft_id)  FROM aircraft));
SELECT setval(pg_get_serial_sequence('route',     'route_id'),     (SELECT MAX(route_id)     FROM route));
SELECT setval(pg_get_serial_sequence('flight',    'flight_id'),    (SELECT MAX(flight_id)    FROM flight));
SELECT setval(pg_get_serial_sequence('passenger', 'passenger_id'), (SELECT MAX(passenger_id) FROM passenger));
