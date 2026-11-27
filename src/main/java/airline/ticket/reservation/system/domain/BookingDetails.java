package airline.ticket.reservation.system.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A booking together with the flight it is for (one row of bookings joined with flight_details). */
public record BookingDetails(
        int bookingId,
        String username,
        int tickets,
        BigDecimal totalPrice,
        LocalDateTime bookedAt,
        Flight flight) {
}
