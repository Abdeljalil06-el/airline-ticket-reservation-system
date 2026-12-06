package airline.ticket.reservation.system.validation;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.TravelClass;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * Validates the admin flight form and converts it to a {@link Flight}.
 *
 * <p>Replaces the validation in FlightFormDialog, which rejected every domestic flight (same
 * country, different city), accepted only "economy"/"refundable" while the database uses
 * "Economy Class" and "Yes"/"No", and required a transit point even for non-stop flights.
 */
public final class FlightValidator {

    private final Clock clock;

    public FlightValidator(Clock clock) {
        this.clock = clock;
    }

    public ValidationResult<Flight> validate(FlightInput in, Integer id) {
        List<String> errors = new ArrayList<>();
        required(errors, in.name(), "Flight name");
        required(errors, in.source(), "Source");
        required(errors, in.destination(), "Destination");
        required(errors, in.baggagePolicy(), "Baggage policy");
        required(errors, in.sourceCountry(), "Source country");
        required(errors, in.destinationCountry(), "Destination country");
        required(errors, in.journeyTimeText(), "Journey time (text)");
        required(errors, in.model(), "Flight model");
        required(errors, in.departAirport(), "Departure airport");
        required(errors, in.arrivalAirport(), "Arrival airport");

        if (!blank(in.source()) && in.source().trim().equalsIgnoreCase(trim(in.destination()))) {
            errors.add("Source and destination must differ");
        }
        Optional<TravelClass> travelClass = TravelClass.parse(trim(in.travelClass()));
        if (travelClass.isEmpty()) {
            errors.add("Class must be Economy, Premium, Business or First");
        }
        Optional<Boolean> refundable = parseRefundable(in.refundable());
        if (refundable.isEmpty()) {
            errors.add("Refundability must be Yes or No");
        }

        LocalDate date = parse(errors, in.date(), LocalDate::parse, "Invalid flight date (YYYY-MM-DD)");
        if (date != null && date.isBefore(LocalDate.now(clock))) {
            errors.add("Flight date cannot be in the past");
        }
        LocalDate arrivalDate = parse(errors, in.arrivalDate(), LocalDate::parse, "Invalid arrival date (YYYY-MM-DD)");
        LocalTime departureTime = parse(errors, in.departureTime(), LocalTime::parse, "Invalid departure time (HH:MM)");
        LocalTime arrivalTime = parse(errors, in.arrivalTime(), LocalTime::parse, "Invalid arrival time (HH:MM)");
        if (date != null && arrivalDate != null && departureTime != null && arrivalTime != null
                && LocalDateTime.of(arrivalDate, arrivalTime).isBefore(LocalDateTime.of(date, departureTime))) {
            errors.add("Arrival cannot be before departure");
        }

        Integer stops = parse(errors, in.stops(), Integer::valueOf, "Stops must be a whole number");
        if (stops != null && stops < 0) {
            errors.add("Stops cannot be negative");
        }
        if (stops != null && stops > 0 && blank(in.transitPoint())) {
            errors.add("Transit point is required when the flight has stops");
        }
        Integer price = parse(errors, in.price(), Integer::valueOf, "Price must be a whole number of BDT");
        if (price != null && price < 0) {
            errors.add("Price cannot be negative");
        }
        Double hours = parse(errors, in.journeyHours(), Double::valueOf, "Journey time must be a number of hours");
        if (hours != null && hours <= 0) {
            errors.add("Journey time must be greater than 0");
        }
        Integer departTerminal = parse(errors, in.departTerminal(), Integer::valueOf, "Departure terminal must be a number");
        Integer arrivalTerminal = parse(errors, in.arrivalTerminal(), Integer::valueOf, "Arrival terminal must be a number");

        if (!errors.isEmpty()) {
            return new ValidationResult<>(null, errors);
        }
        Flight flight = Flight.builder()
                .id(id == null ? 0 : id)
                .name(trim(in.name()))
                .source(trim(in.source()))
                .destination(trim(in.destination()))
                .travelClass(travelClass.get().label())
                .departureDate(date)
                .departureTime(departureTime)
                .arrivalDate(arrivalDate)
                .arrivalTime(arrivalTime)
                .stops(stops)
                .transitPoint(trim(in.transitPoint()))
                .baggagePolicy(trim(in.baggagePolicy()))
                .refundable(refundable.get())
                .price(price)
                .journeyHours(hours)
                .sourceCountry(trim(in.sourceCountry()))
                .destinationCountry(trim(in.destinationCountry()))
                .journeyTimeText(trim(in.journeyTimeText()))
                .model(trim(in.model()))
                .departAirport(trim(in.departAirport()))
                .departTerminal(departTerminal)
                .arrivalAirport(trim(in.arrivalAirport()))
                .arrivalTerminal(arrivalTerminal)
                .build();
        return new ValidationResult<>(flight, errors);
    }

    private static Optional<Boolean> parseRefundable(String text) {
        return switch (trim(text).toLowerCase(Locale.ROOT)) {
            case "yes", "refundable" -> Optional.of(true);
            case "no", "non-refundable", "non refundable" -> Optional.of(false);
            default -> Optional.empty();
        };
    }

    private static <T> T parse(List<String> errors, String text, Function<String, T> parser, String message) {
        try {
            return parser.apply(trim(text));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            errors.add(message);
            return null;
        }
    }

    private static void required(List<String> errors, String value, String field) {
        if (blank(value)) {
            errors.add(field + " is required");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
