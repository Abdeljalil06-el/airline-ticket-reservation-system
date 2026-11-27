package airline.ticket.reservation.system.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Everything the search screen can ask for: the route, class and date chosen on the main page,
 * plus optional filters and a sort order. Immutable; the {@code with...} methods return a copy.
 *
 * <p>This object replaces 21 copy-pasted event handlers in FlightBooking, each hard-coding one
 * combination of filters in its own SQL string. Filters can now be combined freely.
 */
public final class FlightSearchCriteria {

    private final String source;
    private final String destination;
    private final String travelClass;
    private final LocalDate date;
    private final Boolean refundable;
    private final Integer stops;
    private final DepartureTimeSlot timeSlot;
    private final SortOrder sortOrder;

    private FlightSearchCriteria(String source, String destination, String travelClass, LocalDate date,
                                 Boolean refundable, Integer stops, DepartureTimeSlot timeSlot,
                                 SortOrder sortOrder) {
        this.source = Objects.requireNonNull(source, "source");
        this.destination = Objects.requireNonNull(destination, "destination");
        this.travelClass = Objects.requireNonNull(travelClass, "travelClass");
        this.date = Objects.requireNonNull(date, "date");
        this.refundable = refundable;
        this.stops = stops;
        this.timeSlot = timeSlot;
        this.sortOrder = Objects.requireNonNull(sortOrder, "sortOrder");
    }

    /** Route, class and date only: no filters, default order. */
    public static FlightSearchCriteria of(String source, String destination, String travelClass, LocalDate date) {
        return new FlightSearchCriteria(source, destination, travelClass, date, null, null, null, SortOrder.DEFAULT);
    }

    public String source() { return source; }
    public String destination() { return destination; }
    public String travelClass() { return travelClass; }
    public LocalDate date() { return date; }
    public Optional<Boolean> refundable() { return Optional.ofNullable(refundable); }
    public Optional<Integer> stops() { return Optional.ofNullable(stops); }
    public Optional<DepartureTimeSlot> timeSlot() { return Optional.ofNullable(timeSlot); }
    public SortOrder sortOrder() { return sortOrder; }

    /** {@code null} means "any". */
    public FlightSearchCriteria withRefundable(Boolean value) {
        return new FlightSearchCriteria(source, destination, travelClass, date, value, stops, timeSlot, sortOrder);
    }

    /** {@code null} means "any". */
    public FlightSearchCriteria withStops(Integer value) {
        return new FlightSearchCriteria(source, destination, travelClass, date, refundable, value, timeSlot, sortOrder);
    }

    /** {@code null} means "any time". */
    public FlightSearchCriteria withTimeSlot(DepartureTimeSlot value) {
        return new FlightSearchCriteria(source, destination, travelClass, date, refundable, stops, value, sortOrder);
    }

    public FlightSearchCriteria withSortOrder(SortOrder value) {
        return new FlightSearchCriteria(source, destination, travelClass, date, refundable, stops, timeSlot, value);
    }

    /** Same route, class and date, with all filters and sorting cleared. */
    public FlightSearchCriteria withoutFilters() {
        return of(source, destination, travelClass, date);
    }
}
