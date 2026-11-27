package airline.ticket.reservation.system.domain;

import java.time.LocalTime;

/** The four departure-time filters of the search screen. */
public enum DepartureTimeSlot {

    NIGHT(LocalTime.of(0, 0), LocalTime.of(5, 59, 59)),
    MORNING(LocalTime.of(6, 0), LocalTime.of(11, 59, 59)),
    AFTERNOON(LocalTime.of(12, 0), LocalTime.of(17, 59, 59)),
    EVENING(LocalTime.of(18, 0), LocalTime.of(23, 59, 59));

    private final LocalTime start;
    private final LocalTime end;

    DepartureTimeSlot(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }

    public LocalTime start() {
        return start;
    }

    public LocalTime end() {
        return end;
    }

    public boolean contains(LocalTime time) {
        return !time.isBefore(start) && !time.isAfter(end);
    }
}
