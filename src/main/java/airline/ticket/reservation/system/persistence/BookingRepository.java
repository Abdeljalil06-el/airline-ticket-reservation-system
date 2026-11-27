package airline.ticket.reservation.system.persistence;

import airline.ticket.reservation.system.domain.BookingDetails;
import java.math.BigDecimal;
import java.util.List;

/** Access to the bookings table (Repository pattern). */
public interface BookingRepository {

    /** Stores a booking and returns its generated id. */
    int create(String username, int flightId, int tickets, BigDecimal totalPrice);

    List<BookingDetails> findByUsername(String username);

    List<BookingDetails> findAll();

    /** Deletes exactly one booking; returns false if it did not exist. */
    boolean delete(int bookingId);
}
