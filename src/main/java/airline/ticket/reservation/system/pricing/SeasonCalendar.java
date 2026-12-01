package airline.ticket.reservation.system.pricing;

import java.time.LocalDate;

/** Tells which travel season a date falls in ("Peak", "High", "Off-Peak" or "Regular"). */
@FunctionalInterface
public interface SeasonCalendar {

    String seasonOf(LocalDate date);
}
