-- Same tables as sql/horizon.sql, in a form H2 (MySQL mode) accepts. Used by repository tests.
CREATE TABLE flight_details (
  Flight_ID           INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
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
  ArrivalTerminal     INT          NOT NULL
);

CREATE TABLE user_details (
  UserName    VARCHAR(30) NOT NULL PRIMARY KEY,
  FirstName   VARCHAR(30) NOT NULL,
  LastName    VARCHAR(30) NOT NULL,
  Gender      VARCHAR(10) NOT NULL,
  DateOfBirth DATE        NOT NULL,
  Country     VARCHAR(40) NOT NULL,
  ContactNo   VARCHAR(15) NOT NULL,
  PassportNo  VARCHAR(20) NOT NULL UNIQUE,
  Password    VARCHAR(255) NOT NULL
);

CREATE TABLE employee_login (
  Emp_ID   VARCHAR(20)  NOT NULL PRIMARY KEY,
  Password VARCHAR(255) NOT NULL
);

CREATE TABLE bookings (
  Booking_ID    INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
  Username      VARCHAR(40)   NOT NULL,
  Flight_ID     INT           NOT NULL,
  No_of_tickets INT           NOT NULL,
  Total_price   DECIMAL(12,2) NOT NULL,
  Date_Time     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bookings_flight FOREIGN KEY (Flight_ID)
    REFERENCES flight_details (Flight_ID) ON DELETE CASCADE
);
