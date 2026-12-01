package airline.ticket.reservation.system.service;

import airline.ticket.reservation.system.domain.BookingDetails;
import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.persistence.BookingRepository;
import airline.ticket.reservation.system.persistence.FlightRepository;
import airline.ticket.reservation.system.persistence.UserRepository;
import airline.ticket.reservation.system.pricing.PriceCalculator;
import airline.ticket.reservation.system.pricing.PriceQuote;
import java.util.List;

/** Creating, listing and cancelling bookings, for customers and for the admin dashboard. */
public final class BookingService {

    /** Suffix the admin dashboard adds when booking for someone without an account (kept from the original). */
    static final String ADMIN_SUFFIX = "(Admin)";

    private final BookingRepository bookings;
    private final FlightRepository flights;
    private final UserRepository users;
    private final PriceCalculator calculator;

    public BookingService(BookingRepository bookings, FlightRepository flights, UserRepository users,
                          PriceCalculator calculator) {
        this.bookings = bookings;
        this.flights = flights;
        this.users = users;
        this.calculator = calculator;
    }

    public PriceQuote quote(Flight flight, int tickets) {
        return calculator.quote(flight.price(), tickets);
    }

    /** Books the given flight (the one shown on screen) and returns the booking id. */
    public int book(String username, Flight flight, int tickets) {
        PriceQuote quote = quote(flight, tickets);
        return bookings.create(username, flight.id(), tickets, quote.total());
    }

    /** Admin booking by flight id; customers without an account are marked with "(Admin)". */
    public int bookOnBehalfOf(String username, int flightId, int tickets) {
        Flight flight = flights.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("No flight with id " + flightId));
        String bookedFor = users.exists(username) ? username : username + ADMIN_SUFFIX;
        return book(bookedFor, flight, tickets);
    }

    public List<BookingDetails> bookingsOf(String username) {
        return bookings.findByUsername(username);
    }

    public List<BookingDetails> allBookings() {
        return bookings.findAll();
    }

    public boolean cancel(int bookingId) {
        return bookings.delete(bookingId);
    }
}
