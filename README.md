# Airline Ticket Reservation System (refactored)

[![CI](https://github.com/Abdeljalil06-el/airline-ticket-reservation-system/actions/workflows/ci.yml/badge.svg)](https://github.com/Abdeljalil06-el/airline-ticket-reservation-system/actions/workflows/ci.yml)

A Java Swing desktop application for booking domestic flights in Bangladesh, backed by MySQL, with an
optional machine-learning service that recommends whether to buy a ticket now or wait.

This repository is a **refactoring project** for the Software Engineering module. We started from an
existing open-source project (original author: Samsul Arifin, see the first commits) and refactored it
while keeping its behaviour: separation of concerns, SOLID, design patterns, test-driven development,
CI/CD and Docker.

---

## Features

| Customer | Administrator |
|---|---|
| Create an account, log in, "remember me" (username only) | Log in with an employee id |
| Search flights by route, class and date | List, add, edit, view and delete flights |
| Filter (refundable, stops, departure time) **and** sort (cheapest, fastest, earliest) together | List all bookings, cancel one booking |
| "Buy now / wait" advice per flight (needs the prediction service) | Book tickets for a customer |
| Book up to 4 tickets with a 3% convenience fee | |
| See and cancel own bookings, edit profile and password | |

## What was refactored (summary)

| Area | Before | After |
|---|---|---|
| Build | NetBeans project with JARs from the author's PC | Maven, runnable JAR, GitHub Actions |
| Structure | 25 classes in one package | `ui`, `domain`, `persistence`, `service`, `pricing`, `validation`, `config` |
| Data access | SQL in 9 screens, connection string copied 33 times | Repository interfaces + JDBC implementations, settings from environment |
| Search screen | 21 copy-pasted handlers, ~6,300 lines | One `refreshResults()` + criteria object + Strategy for sorting, ~3,700 lines (mostly generated layout) |
| Session | static `SessionManager` | `UserSession` inside the `AppContext` composition root, passed to screens |
| Passwords | Plain text, AES "remember me" with a key in the source | Salted PBKDF2, old passwords upgraded at login, username-only "remember me" |
| Tests | none | 73 tests (unit, H2 integration, HTTP stub), 88% line coverage of non-UI code |

Bugs fixed along the way: wrong flight booked after sorting/filtering, crash with more than 10 results,
wrong journey duration sent to the price model, admin form rejecting every domestic flight, double
handler on the registration button, contradictory phone/age/ticket rules, cancelling deleting every
booking of the user on that flight, case-sensitive table name on Linux.

## Architecture

```mermaid
flowchart TD
    UI["Swing screens (ui)"] --> S["Services<br/>AuthService, FlightSearchService,<br/>BookingService, PriceAdviceService"]
    CTX["AppContext (composition root)"] -. injects .-> UI
    S --> R["Repository interfaces (persistence)"]
    S --> C["PricePredictionClient"]
    S --> D["Domain + validation"]
    J["JDBC repositories"] -- implements --> R
    H["HttpPricePredictionClient (Adapter)"] -- implements --> C
    J --> DB[("MySQL")]
    H --> ML["Python price API"]
```

Main classes of the search and booking flow:

```mermaid
classDiagram
    class FlightBooking {
      -FlightSearchCriteria baseCriteria
      -SortOrder sortOrder
      -refreshResults()
      -selectFlight(int)
    }
    class FlightSearchCriteria {
      +withRefundable(Boolean)
      +withStops(Integer)
      +withTimeSlot(DepartureTimeSlot)
      +withSortOrder(SortOrder)
    }
    class SortOrder {
      <<enumeration>>
      DEFAULT
      CHEAPEST
      FASTEST
      EARLIEST
      +comparator()
    }
    class FlightSearchService {
      +search(criteria) List~Flight~
    }
    class BookingService {
      +quote(flight, tickets) PriceQuote
      +book(username, flight, tickets) int
      +cancel(bookingId) boolean
    }
    class PriceAdviceService {
      +adviseFor(flight) PriceAdvice
    }
    class FlightRepository {
      <<interface>>
      +search(criteria) List~Flight~
      +findById(id) Optional~Flight~
    }
    class BookingRepository {
      <<interface>>
      +create(username, flightId, tickets, total) int
      +delete(bookingId) boolean
    }
    class PricePredictionClient {
      <<interface>>
      +predict(request) double
    }
    FlightBooking --> FlightSearchService
    FlightBooking --> BookingService
    FlightBooking --> PriceAdviceService
    FlightBooking ..> FlightSearchCriteria
    FlightSearchCriteria --> SortOrder
    FlightSearchService --> FlightRepository
    BookingService --> BookingRepository
    BookingService --> PriceCalculator
    PriceAdviceService --> PricePredictionClient
    PriceAdviceService --> PriceAdvisor
    JdbcFlightRepository ..|> FlightRepository
    JdbcBookingRepository ..|> BookingRepository
    HttpPricePredictionClient ..|> PricePredictionClient
```

## Requirements

- JDK 17 or newer
- Maven 3.9+
- MySQL 8: either with Docker (recommended) or an existing MySQL / XAMPP installation

## Setup

### 1. Database

**With Docker** (creates the `horizon` database with demo data):

```bash
docker compose up -d
```

**Without Docker** (XAMPP or a local MySQL): import the script, which creates the database and tables:

```bash
mysql -u root < sql/horizon.sql
```

### 2. Build and run

```bash
mvn verify                                   # compile, run tests, check coverage, build the jar
java -jar target/airline-reservation.jar     # start the application
```

### Configuration

All settings are optional; the defaults match the original project.

| Environment variable | Default | Meaning |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/horizon` | JDBC URL |
| `DB_USER` | `root` | Database user |
| `DB_PASSWORD` | *(empty)* | Database password |
| `PREDICTION_URL` | `http://127.0.0.1:5000/predict` | Price prediction service |
| `HOLIDAY_CALENDAR` | `data/Holiday_Calendar.csv` | Holiday/season calendar (CSV: `date,type,name,notes`); if missing every date is "Regular" |

### Demo accounts (from `sql/horizon.sql`)

| Role | Login | Password |
|---|---|---|
| Customer | `demo` | `demo123` |
| Customer | `rahma` | `rahma123` |
| Admin | employee id `1001` | `admin123` |

Demo flights are created relative to today's date (for example Dhaka -> Sylhet, Economy Class, 7 days from
now). The seed passwords are plain text on purpose: they are replaced by hashes at the first login.

## Usage

1. Choose **User** or **Admin** on the start screen.
2. Customer: log in (or create an account), choose route, class and date, then **Search**.
3. On the results screen combine filters (refundable, stops, departure time) with a sort button; **Clear
   Filters** resets them. Click **Select** on a flight, choose the number of tickets and **Buy Now**.
4. **My Bookings** lists and cancels bookings; **My Details** edits the profile (current password required).
5. Admin: manage flights, see and cancel bookings, or book a ticket for a customer by flight id.

The buy/wait advice needs the Python price service at `PREDICTION_URL`. The service's code is not part
of the original repository (only its datasets in `Price_Prediction/`); without it each flight shows
"Prediction error" and everything else works.

## Tests

```bash
mvn test        # 73 tests
mvn verify      # tests + JaCoCo coverage check (>= 70% lines, UI excluded) + jar
```

- Unit tests: pricing, buy/wait advice (characterization tests of the original rule), validators,
  password hashing, services (Mockito), holiday calendar.
- Integration tests: JDBC repositories against an in-memory H2 database in MySQL mode.
- HTTP adapter tests against a small local HTTP server.
- Coverage report: `target/site/jacoco/index.html`.

## Continuous integration

`.github/workflows/ci.yml` runs on pushes to `main` and the team branches and on pull requests:

1. **Build, test and coverage**: `mvn verify`; uploads the coverage report and the jar.
2. **Database schema**: loads `sql/horizon.sql` into a MySQL 8 service and checks the demo data.

## Project structure

```
src/main/java/airline/ticket/reservation/system/
  App.java, AppContext.java   entry point and composition root
  config/                     database settings
  domain/                     Flight, FlightSearchCriteria, SortOrder, UserSession, ...
  persistence/                repository interfaces; jdbc/ implementations
  service/                    AuthService, BookingService, FlightSearchService, PasswordHasher, ...
  pricing/                    PriceCalculator, PriceAdvisor, PriceAdviceService, prediction client
  validation/                 UserValidator, FlightValidator
  ui/                         Swing screens (NetBeans forms)
src/test/                     tests and the H2 schema
sql/horizon.sql               MySQL schema + demo data
experimental/voice-assistant/ original voice assistant, not built (needs private cloud credentials)
Price_Prediction/             datasets of the original price model
```
