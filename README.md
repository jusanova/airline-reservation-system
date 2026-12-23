# Flyghting: airline reservation system

A flight booking web app: search flights between airports, pick dates that actually have flights,
add passengers and pay for the booking.

| Part | Tech |
|---|---|
| Frontend | React 19, Vite 7, React Router (`frontend/`) |
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, MapStruct (`backend/`) |
| Database | PostgreSQL 17 (bookings, passengers, flights, reference data) |
| Search | Elasticsearch 8.18 (flight search and available dates) |

## Features

- **Airport autocomplete:** type 2+ letters (`rig`) and pick an airport from live suggestions.
- **Flight-aware calendar:** past days are disabled; once both airports are picked, only days with flights can be selected.
- **One-way and round-trip search** with ticket-style results and "seats left" hints.
- **Booking:** create or reuse passengers (names in any alphabet, e.g. *Jānis Bērziņš*), add them to the flights, pay.
- **Seat inventory:**
  - Adding a passenger takes a seat atomically, and full flights are hidden from search.
  - Removing a passenger, changing their flight or cancelling the booking gives the seat back.
  - Unpaid bookings expire after 30 minutes and release their seats.

## Prerequisites

- Java 21
- Node.js 20.19+ (or 22+)
- Docker Desktop

## Running locally

### 1. Start PostgreSQL, Elasticsearch and Kibana

```bash
docker compose up -d
```

On the **first** start (empty `pg-data` volume) Postgres automatically:

1. Creates the schema from `backend/src/main/resources/create.sql`.
2. Loads the sample data from `backend/src/main/resources/data/*.csv`, using `backend/src/main/resources/db/load-data.sql`.

That's about 4,800 airports, 34,000 routes and 521 flights.

> **Already have a container called `airline-postgres`?** `docker compose up` will refuse to start with a name conflict.
> Either keep using your existing container (it is on the same port with the same database name, so just run `docker compose up -d elasticsearch kibana`),
> or remove it first with `docker rm -f airline-postgres`. Removing it deletes that container's data unless it used a named volume.

### 2. Start the backend (port 8080)

```bash
./mvnw -pl backend spring-boot:run        # Windows: mvnw.cmd -pl backend spring-boot:run
```

Or run `AirlineReservationSystemApplication` from IntelliJ.

On startup, if the Elasticsearch index `flights` does not exist yet, the backend creates it and fills it from the `flight` table.
It uses the mapping in `backend/src/main/resources/elasticsearch/flights-index.json`. An existing index is never modified.

### 3. Start the frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>.

## Configuration

The backend reads these environment variables. The defaults match `docker-compose.yml`, so nothing needs to be set for local development.

| Variable | Default | Used for |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/airline-reservation-system` | Database connection |
| `DB_USERNAME` | `postgres` | Database user (also used by docker compose) |
| `DB_PASSWORD` | `password` | Database password (also used by docker compose). **Set your own outside local dev.** |
| `ELASTICSEARCH_URL` | `http://localhost:9200` | Elasticsearch |

Booking expiry is configured in `application.yaml`:

- `booking.pending-ttl` (default `PT30M`): how long an unpaid booking may stay PENDING.
- `booking.expiry-check-interval` (default `PT1M`): how often stale bookings are checked.

## Resetting the data

```bash
docker compose down -v               # deletes the pg-data and es-data volumes
docker compose up -d                 # schema + CSV data are loaded again
```

Then restart the backend; it rebuilds the search index.

To rebuild only the search index, run `curl -X DELETE localhost:9200/flights` and restart the backend.

## Main API endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/airports/suggest?q=rig&limit=8` | Airport autocomplete |
| GET | `/flights/available-dates?origin=RIX&destination=BRU` | Days with flights on a route |
| GET | `/flights/transport/{origin}/{destination}/{yyMMdd}` | One-way search |
| GET | `/flights/transport/{origin}/{destination}/{yyMMdd}/{yyMMdd}` | Round-trip search |
| POST | `/bookings` | Create an empty booking |
| POST | `/bookings/{id}/items` | Add a passenger to a flight (takes a seat) |
| POST | `/bookings/{id}/payments` | Pay and confirm the booking |
| GET/POST | `/passengers` | List / create passengers |

`origin` and `destination` accept an airport IATA code, city code/name or country code/name.

## Tests

```bash
./mvnw -pl backend test -Dtest='BookingServiceTest,BookingValidationServiceTest,FlightServiceTest,PaymentServiceTest,PassengerValidationTest'
```

These are unit tests and need no running services.
`AirlineReservationSystemApplicationTests` starts the full application, so it needs Postgres and Elasticsearch running.

## Project structure

```
backend/
  src/main/java/.../web          REST controllers, exception handler
  src/main/java/.../application  services, mappers, validation, config
  src/main/java/.../persistence  entities, DTOs, repositories, search document
  src/main/resources
    create.sql                   database schema
    db/load-data.sql             CSV import (run by docker compose)
    data/*.csv                   sample data
    elasticsearch/               search index mapping
frontend/
  src/pages                      search, results, booking pages
  src/components                 autocomplete, date picker, flight card, header
  src/api                        HTTP calls to the backend
docker-compose.yml               Postgres, Elasticsearch, Kibana
```
