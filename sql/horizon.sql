-- ---------------------------------------------------------------------------
-- Airline Ticket Reservation System - database schema and demo data
--
-- Works with MySQL 8 / MariaDB (XAMPP) and with the docker-compose MySQL
-- service (this file is mounted as an init script).
--
-- The previous dump did not match the code: column names differed
-- (`Flight Name` vs Flight_Name, `User Name` vs UserName, ...) and the
-- `bookings` and `employee_login` tables used by the application were missing.
-- Table names are lower case so the script also works on Linux, where MySQL
-- table names are case-sensitive.
-- ---------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS horizon CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE horizon;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS flight_details;
DROP TABLE IF EXISTS user_details;
DROP TABLE IF EXISTS employee_login;

CREATE TABLE flight_details (
  Flight_ID           INT          NOT NULL AUTO_INCREMENT,
  Flight_Name         VARCHAR(100) NOT NULL,
  Source              VARCHAR(50)  NOT NULL,
  Destination         VARCHAR(50)  NOT NULL,
  Class               VARCHAR(30)  NOT NULL,
  `Date`              DATE         NOT NULL,
  Departure_Time      TIME         NOT NULL,
  Arrival_Time        TIME         NOT NULL,
  Arrival_Date        DATE         NOT NULL,
  No_of_Stops         INT          NOT NULL DEFAULT 0,
  Transitional_Point  VARCHAR(50)  NOT NULL DEFAULT '',
  Baggage_Policy      VARCHAR(20)  NOT NULL,
  Refundability       VARCHAR(10)  NOT NULL,
  Price               INT          NOT NULL,
  Journey_Time        DOUBLE       NOT NULL,
  Source_Country      VARCHAR(30)  NOT NULL,
  Destination_Country VARCHAR(30)  NOT NULL,
  `Journey_Time(txt)` VARCHAR(30)  NOT NULL,
  Flight_Model        VARCHAR(50)  NOT NULL,
  DepartAirportName   VARCHAR(80)  NOT NULL,
  DepartTerminal      INT          NOT NULL,
  ArrivalAirportName  VARCHAR(80)  NOT NULL,
  ArrivalTerminal     INT          NOT NULL,
  PRIMARY KEY (Flight_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_details (
  UserName    VARCHAR(30) NOT NULL,
  FirstName   VARCHAR(30) NOT NULL,
  LastName    VARCHAR(30) NOT NULL,
  Gender      VARCHAR(10) NOT NULL,
  DateOfBirth DATE        NOT NULL,
  Country     VARCHAR(40) NOT NULL,
  ContactNo   VARCHAR(15) NOT NULL,
  PassportNo  VARCHAR(20) NOT NULL,
  Password    TEXT        NOT NULL,
  PRIMARY KEY (UserName),
  UNIQUE KEY uk_passport (PassportNo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE employee_login (
  Emp_ID   VARCHAR(20) NOT NULL,
  Password TEXT        NOT NULL,
  PRIMARY KEY (Emp_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Booking_ID is new: cancelling a booking used to delete every booking of the
-- user on the same flight, because rows had no identifier.
CREATE TABLE bookings (
  Booking_ID    INT           NOT NULL AUTO_INCREMENT,
  Username      VARCHAR(40)   NOT NULL,
  Flight_ID     INT           NOT NULL,
  No_of_tickets INT           NOT NULL,
  Total_price   DECIMAL(12,2) NOT NULL,
  Date_Time     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Booking_ID),
  KEY idx_bookings_user (Username),
  CONSTRAINT fk_bookings_flight FOREIGN KEY (Flight_ID)
    REFERENCES flight_details (Flight_ID) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------------
-- Demo data. Flight dates are relative to the day the script runs, so the
-- search screen (which only allows the next two months) always finds flights.
-- ---------------------------------------------------------------------------

INSERT INTO employee_login (Emp_ID, Password) VALUES ('1001', 'admin123');

INSERT INTO user_details (UserName, FirstName, LastName, Gender, DateOfBirth, Country, ContactNo, PassportNo, Password) VALUES
('demo',  'Demo',  'User',   'Male',   '1999-01-15', 'Bangladesh', '01712345678', 'AB123456', 'demo123'),
('rahma', 'Rahma', 'Khatun', 'Female', '1995-06-02', 'Bangladesh', '01898765432', 'BD765432', 'rahma123');

INSERT INTO flight_details (Flight_Name, Source, Destination, Class, `Date`, Departure_Time, Arrival_Time, Arrival_Date, No_of_Stops, Transitional_Point, Baggage_Policy, Refundability, Price, Journey_Time, Source_Country, Destination_Country, `Journey_Time(txt)`, Flight_Model, DepartAirportName, DepartTerminal, ArrivalAirportName, ArrivalTerminal) VALUES
('Biman Bangladesh Airlines', 'Dhaka', 'Sylhet', 'Economy Class', CURDATE() + INTERVAL 7 DAY, '07:30:00', '08:30:00', CURDATE() + INTERVAL 7 DAY, 0, '', '20 Kg', 'Yes', 5200, 1.0,  'Bangladesh', 'Bangladesh', '01 hour 00 minute', 'Boeing 737-800',  'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('US-Bangla Airlines',        'Dhaka', 'Sylhet', 'Economy Class', CURDATE() + INTERVAL 7 DAY, '10:15:00', '11:10:00', CURDATE() + INTERVAL 7 DAY, 0, '', '20 Kg', 'No',  4500, 0.92, 'Bangladesh', 'Bangladesh', '00 hour 55 minute', 'ATR 72-600',      'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('NOVOAIR',                   'Dhaka', 'Sylhet', 'Economy Class', CURDATE() + INTERVAL 7 DAY, '13:45:00', '16:00:00', CURDATE() + INTERVAL 7 DAY, 1, 'Chattogram', '15 Kg', 'No', 3900, 2.25, 'Bangladesh', 'Bangladesh', '02 hour 15 minute', 'ATR 72-500', 'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('Air Astra',                 'Dhaka', 'Sylhet', 'Economy Class', CURDATE() + INTERVAL 7 DAY, '19:30:00', '20:35:00', CURDATE() + INTERVAL 7 DAY, 0, '', '20 Kg', 'Yes', 6100, 1.08, 'Bangladesh', 'Bangladesh', '01 hour 05 minute', 'ATR 72-600',      'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('Biman Bangladesh Airlines', 'Dhaka', 'Sylhet', 'Economy Class', CURDATE() + INTERVAL 7 DAY, '04:50:00', '07:20:00', CURDATE() + INTERVAL 7 DAY, 1, 'Chattogram', '20 Kg', 'Yes', 4800, 2.5, 'Bangladesh', 'Bangladesh', '02 hour 30 minute', 'Dash 8-Q400', 'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('Biman Bangladesh Airlines', 'Dhaka', 'Sylhet', 'Business Class', CURDATE() + INTERVAL 7 DAY, '07:30:00', '08:30:00', CURDATE() + INTERVAL 7 DAY, 0, '', '30 Kg', 'Yes', 11500, 1.0, 'Bangladesh', 'Bangladesh', '01 hour 00 minute', 'Boeing 737-800', 'Hazrat Shahjalal International Airport', 2, 'Osmani International Airport', 1),
('US-Bangla Airlines',        'Dhaka', 'Chattogram', 'Economy Class', CURDATE() + INTERVAL 3 DAY, '08:00:00', '09:00:00', CURDATE() + INTERVAL 3 DAY, 0, '', '20 Kg', 'No',  4200, 1.0, 'Bangladesh', 'Bangladesh', '01 hour 00 minute', 'ATR 72-600', 'Hazrat Shahjalal International Airport', 2, 'Shah Amanat International Airport', 1),
('NOVOAIR',                   'Dhaka', 'Chattogram', 'Economy Class', CURDATE() + INTERVAL 3 DAY, '17:20:00', '18:15:00', CURDATE() + INTERVAL 3 DAY, 0, '', '20 Kg', 'Yes', 4700, 0.92, 'Bangladesh', 'Bangladesh', '00 hour 55 minute', 'ATR 72-500', 'Hazrat Shahjalal International Airport', 2, 'Shah Amanat International Airport', 1),
('Biman Bangladesh Airlines', 'Dhaka', 'Cox''s Bazar', 'Economy Class', CURDATE() + INTERVAL 14 DAY, '09:40:00', '10:45:00', CURDATE() + INTERVAL 14 DAY, 0, '', '20 Kg', 'Yes', 6800, 1.08, 'Bangladesh', 'Bangladesh', '01 hour 05 minute', 'Boeing 737-800', 'Hazrat Shahjalal International Airport', 2, 'Cox''s Bazar Airport', 1),
('US-Bangla Airlines',        'Chattogram', 'Dhaka', 'Economy Class', CURDATE() + INTERVAL 10 DAY, '12:00:00', '13:00:00', CURDATE() + INTERVAL 10 DAY, 0, '', '20 Kg', 'No', 4300, 1.0, 'Bangladesh', 'Bangladesh', '01 hour 00 minute', 'ATR 72-600', 'Shah Amanat International Airport', 1, 'Hazrat Shahjalal International Airport', 2);
