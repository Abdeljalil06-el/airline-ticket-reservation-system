package airline.ticket.reservation.system.domain;

import java.util.Comparator;

/**
 * How search results are ordered (Strategy pattern: each constant carries its own comparison).
 * Before the refactoring each order was a separate 110-line copy of the search code that
 * differed only in its ORDER BY clause, and none of them could be combined with the filters.
 */
public enum SortOrder {

    /** Order in which flights were entered (what the original "Show" button displayed). */
    DEFAULT(Comparator.comparingInt(Flight::id)),
    CHEAPEST(Comparator.comparingInt(Flight::price)),
    FASTEST(Comparator.comparingDouble(Flight::journeyHours)),
    EARLIEST(Comparator.comparing(Flight::departureTime));

    private final Comparator<Flight> comparator;

    SortOrder(Comparator<Flight> comparator) {
        this.comparator = comparator;
    }

    /** Ties are broken by flight id so results are always in a predictable order. */
    public Comparator<Flight> comparator() {
        return comparator.thenComparingInt(Flight::id);
    }
}
