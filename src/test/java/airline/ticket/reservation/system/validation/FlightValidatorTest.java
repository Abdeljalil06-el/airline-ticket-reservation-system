package airline.ticket.reservation.system.validation;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.Flight;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class FlightValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2030, 6, 15);
    private final FlightValidator validator =
            new FlightValidator(Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    /** A domestic Dhaka -> Sylhet flight, written exactly as the admin types it. */
    private static FlightInput domestic() {
        return new FlightInput("Test Air", "Dhaka", "Sylhet", "Economy Class", "2030-07-01", "09:00", "10:00",
                "2030-07-01", "0", "", "20 Kg", "Yes", "5000", "1", "Bangladesh", "Bangladesh",
                "01 hour 00 minute", "ATR 72", "Hazrat Shahjalal International Airport", "2",
                "Osmani International Airport", "1");
    }

    @Test
    void domesticFlightIsAccepted() {
        // Bug B4: the old form rejected every flight with the same source and destination country.
        ValidationResult<Flight> result = validator.validate(domestic(), null);

        assertThat(result.errors()).isEmpty();
        Flight flight = result.value();
        assertThat(flight.travelClass()).isEqualTo("Economy Class");
        assertThat(flight.refundable()).isTrue();
        assertThat(flight.departureTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(flight.price()).isEqualTo(5000);
    }

    @Test
    void acceptsTheValuesStoredInTheDatabase() {
        // Values loaded back from the database for editing: class labels, Yes/No, times with seconds.
        FlightInput fromDatabase = new FlightInput("Test Air", "Dhaka", "Sylhet", "Business Class", "2030-07-01",
                "09:00:00", "10:00:00", "2030-07-01", "1", "Chattogram", "30 Kg", "No", "9000", "1.5",
                "Bangladesh", "Bangladesh", "01 hour 30 minute", "ATR 72", "A", "2", "B", "1");

        ValidationResult<Flight> result = validator.validate(fromDatabase, 7);

        assertThat(result.errors()).isEmpty();
        assertThat(result.value().id()).isEqualTo(7);
        assertThat(result.value().refundable()).isFalse();
    }

    @Test
    void classAndRefundabilityMustBeKnownValues() {
        FlightInput in = domestic();
        FlightInput bad = new FlightInput(in.name(), in.source(), in.destination(), "Cargo", in.date(),
                in.departureTime(), in.arrivalTime(), in.arrivalDate(), in.stops(), in.transitPoint(),
                in.baggagePolicy(), "Maybe", in.price(), in.journeyHours(), in.sourceCountry(),
                in.destinationCountry(), in.journeyTimeText(), in.model(), in.departAirport(), in.departTerminal(),
                in.arrivalAirport(), in.arrivalTerminal());

        assertThat(validator.validate(bad, null).errors())
                .anyMatch(e -> e.contains("Class"))
                .anyMatch(e -> e.contains("Refundability"));
    }

    @Test
    void sourceAndDestinationMustDiffer() {
        FlightInput in = domestic();
        FlightInput sameCity = new FlightInput(in.name(), "Dhaka", "Dhaka", in.travelClass(), in.date(),
                in.departureTime(), in.arrivalTime(), in.arrivalDate(), in.stops(), in.transitPoint(),
                in.baggagePolicy(), in.refundable(), in.price(), in.journeyHours(), in.sourceCountry(),
                in.destinationCountry(), in.journeyTimeText(), in.model(), in.departAirport(), in.departTerminal(),
                in.arrivalAirport(), in.arrivalTerminal());

        assertThat(validator.validate(sameCity, null).errors()).anyMatch(e -> e.contains("differ"));
    }

    @Test
    void transitPointIsOnlyRequiredWhenTheFlightHasStops() {
        FlightInput in = domestic();
        FlightInput oneStopWithoutTransit = new FlightInput(in.name(), in.source(), in.destination(),
                in.travelClass(), in.date(), in.departureTime(), in.arrivalTime(), in.arrivalDate(), "1", "",
                in.baggagePolicy(), in.refundable(), in.price(), in.journeyHours(), in.sourceCountry(),
                in.destinationCountry(), in.journeyTimeText(), in.model(), in.departAirport(), in.departTerminal(),
                in.arrivalAirport(), in.arrivalTerminal());

        assertThat(validator.validate(domestic(), null).errors()).isEmpty();
        assertThat(validator.validate(oneStopWithoutTransit, null).errors()).anyMatch(e -> e.contains("Transit"));
    }

    @Test
    void datesTimesAndNumbersAreChecked() {
        FlightInput badValues = new FlightInput("Test Air", "Dhaka", "Sylhet", "Economy Class", "2030-06-14",
                "25:00", "10:00", "01/07/2030", "-1", "", "20 Kg", "Yes", "5000.50", "0", "Bangladesh",
                "Bangladesh", "x", "ATR 72", "A", "two", "B", "1");

        assertThat(validator.validate(badValues, null).errors())
                .anyMatch(e -> e.contains("past"))
                .anyMatch(e -> e.contains("departure time"))
                .anyMatch(e -> e.contains("arrival date"))
                .anyMatch(e -> e.contains("Stops"))
                .anyMatch(e -> e.contains("Price"))
                .anyMatch(e -> e.contains("Journey time"))
                .anyMatch(e -> e.contains("terminal"));
        assertThat(validator.validate(badValues, null).value()).isNull();
    }

    @Test
    void arrivalCannotBeBeforeDeparture() {
        FlightInput in = domestic();
        FlightInput backwards = new FlightInput(in.name(), in.source(), in.destination(), in.travelClass(),
                in.date(), "10:00", "09:00", in.date(), in.stops(), in.transitPoint(), in.baggagePolicy(),
                in.refundable(), in.price(), in.journeyHours(), in.sourceCountry(), in.destinationCountry(),
                in.journeyTimeText(), in.model(), in.departAirport(), in.departTerminal(), in.arrivalAirport(),
                in.arrivalTerminal());

        assertThat(validator.validate(backwards, null).errors()).anyMatch(e -> e.contains("Arrival"));
    }

    @Test
    void missingFieldsAreNamed() {
        FlightInput empty = new FlightInput("", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "",
                "", "", "", "", "");

        assertThat(validator.validate(empty, null).errors()).anyMatch(e -> e.contains("Flight name is required"));
    }
}
