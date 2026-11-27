package airline.ticket.reservation.system.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * Cabin classes, with the exact labels stored in the database and shown in the search form.
 * Before the refactoring the search form used "Economy Class" while the admin flight form only
 * accepted "economy", so an admin could not create a flight that customers could find.
 */
public enum TravelClass {

    ECONOMY("Economy Class"),
    PREMIUM("Premium Class"),
    BUSINESS("Business Class"),
    FIRST("First Class");

    private final String label;

    TravelClass(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Accepts the label ("Economy Class") or the short name ("economy"), ignoring case. */
    public static Optional<TravelClass> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String value = text.trim();
        return Arrays.stream(values())
                .filter(c -> c.label.equalsIgnoreCase(value) || c.name().equalsIgnoreCase(value))
                .findFirst();
    }

    public static String[] labels() {
        return Arrays.stream(values()).map(TravelClass::label).toArray(String[]::new);
    }

    @Override
    public String toString() {
        return label;
    }
}
