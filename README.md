<div align="center">

# ✈️ Airline Ticket Reservation System

### A Java desktop application for booking domestic flights
### with ML-based flight price advice (refactored version)

![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

</div>

---

## ✨ Overview

**Airline Ticket Reservation System** is a desktop application built with **Java Swing** and
**MySQL** for searching and booking Bangladesh domestic flights. An optional **Python Flask**
service predicts future prices, so each flight shows a *buy now / wait* advice.

This repository is a **refactoring** of the original project by Samsul Arifin, done for our
Software Engineering module. The behaviour is kept; the code is reorganised into layers
(SOLID, design patterns), covered by tests, and built with Maven, Docker and GitHub Actions.

---

## 🚀 Features

| Feature | Description |
|---|---|
| 🔐 Secure Login | Salted PBKDF2 password hashes; "remember me" stores only the username |
| ✈️ Flight Search | Search by source, destination, date and class |
| 🔎 Filters & Sorting | Refundable, stops and departure time filters, combined with cheapest / fastest / earliest |
| 🤖 ML Price Advice | Buy now / wait advice from the Python price prediction API |
| 📋 Booking System | Book up to 4 tickets (3% fee), view and cancel bookings |
| 👤 My Details | Edit profile and password |
| 👨‍💼 Admin Panel | Manage flights and bookings, book tickets for customers |
| 📅 Holiday Awareness | The season of the departure date is sent to the price model |
| 🌙 Dark / Light Mode | Toggle between dark and light UI themes |

---

## 🛠️ Tech Stack

```
Language          →  Java 17
GUI Framework     →  Java Swing + FlatLaf
Build             →  Maven
Database          →  MySQL 8 (Docker Compose or XAMPP)
Tests             →  JUnit 5, Mockito, AssertJ, H2, JaCoCo
CI                →  GitHub Actions
Price Prediction  →  Python Flask API (Random Forest model)
```

---

## 🔧 What Was Refactored

| Before | After |
|---|---|
| NetBeans project with local JAR files | Maven build, runnable JAR, GitHub Actions CI |
| 25 classes in one package | Layers: `ui`, `domain`, `persistence`, `service`, `pricing`, `validation`, `config` |
| SQL in every screen, DB URL copied 33 times | Repository interfaces + JDBC implementations |
| `FlightBooking`: 21 copy-pasted handlers (~6,300 lines) | One `refreshResults()`, a criteria object and a Strategy for sorting |
| Static `SessionManager` | `AppContext` composition root with constructor injection |
| Plain-text passwords, AES key in the source code | PBKDF2 hashes, old passwords upgraded at login |
| No tests | 73 tests, 88% line coverage of non-UI code |

**Bugs fixed:** wrong flight booked after sorting/filtering, crash with more than 10 results,
wrong duration sent to the price model, admin form rejecting domestic flights, double handler on
the register button, inconsistent phone/age/ticket rules, cancel deleting several bookings,
case-sensitive table name on Linux.

```mermaid
flowchart TD
    UI["Swing screens"] --> S["Services"]
    CTX["AppContext"] -. injects .-> UI
    S --> R["Repository interfaces"]
    S --> C["PricePredictionClient"]
    J["JDBC repositories"] -- implements --> R
    H["HTTP adapter"] -- implements --> C
    J --> DB[("MySQL")]
    H --> ML["Python price API"]
```

---

## 📁 Project Structure

```
airline-ticket-reservation-system/
├── src/main/java/airline/ticket/reservation/system/
│   ├── App.java, AppContext.java   ← Entry point and composition root
│   ├── domain/                     ← Flight, search criteria, sort orders, session
│   ├── persistence/                ← Repository interfaces + JDBC implementations
│   ├── service/                    ← Authentication, search, booking
│   ├── pricing/                    ← Fee calculation, price advice, ML API client
│   ├── validation/                 ← User and flight validation rules
│   ├── config/                     ← Database settings
│   └── ui/                         ← Swing screens
├── src/test/                       ← Unit and integration tests
├── sql/horizon.sql                 ← Database schema + demo data
├── docker-compose.yml              ← MySQL in Docker
├── experimental/voice-assistant/   ← Original voice assistant (not built)
└── Price_Prediction/               ← Datasets of the price model
```

---

## ⚙️ Requirements

- ✅ Java JDK 17 or higher
- ✅ Maven 3.9 or higher
- ✅ MySQL 8, with Docker or XAMPP
- ⭕ Optional: the Python price prediction API on `localhost:5000`

---

## ▶️ How to Run

### Step 1 — Start the database
With Docker:
```bash
docker compose up -d
```
Or with XAMPP: start **MySQL** and run `sql/horizon.sql` in phpMyAdmin (the script creates the
`horizon` database).

### Step 2 — Build and start the application
```bash
mvn verify
java -jar target/airline-reservation.jar
```

Settings can be changed with environment variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`,
`PREDICTION_URL`, `HOLIDAY_CALENDAR`. Without the Python API the application works normally and
each flight shows "Prediction error" instead of the advice.

---

## 🔑 Default Login

```
Customer  →  demo / demo123
Admin     →  1001 / admin123
```

New users can register directly from the login screen.

---

## 🧪 Tests & CI

```bash
mvn test      # 73 tests
mvn verify    # tests + coverage check (at least 70%) + runnable jar
```

GitHub Actions builds and tests the project on pushes to the main and team branches and on pull
requests, and loads `sql/horizon.sql` into a real MySQL service.

---

## 👨‍💻 Authors

Original project by **Samsul Arifin** ([samsul-arifin-17](https://github.com/samsul-arifin-17)).
Refactored by our Software Engineering module team.
