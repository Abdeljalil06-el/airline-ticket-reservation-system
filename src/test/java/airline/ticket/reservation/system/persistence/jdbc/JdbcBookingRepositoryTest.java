package airline.ticket.reservation.system.persistence.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.BookingDetails;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcBookingRepositoryTest {

    private TestDatabase db;
    private JdbcBookingRepository bookings;
    private int flightId;

    @BeforeEach
    void setUp() {
        db = TestDatabase.create();
        bookings = new JdbcBookingRepository(db);
        flightId = new JdbcFlightRepository(db).insert(TestDatabase.sampleFlight(LocalDate.of(2030, 1, 10)).build());
    }

    @AfterEach
    void tearDown() throws SQLException {
        db.close();
    }

    @Test
    void createdBookingIsListedForItsUserWithFlightDetails() {
        int id = bookings.create("demo", flightId, 2, new BigDecimal("10300.00"));
        bookings.create("someone-else", flightId, 1, new BigDecimal("5150.00"));

        assertThat(bookings.findByUsername("demo")).singleElement().satisfies(booking -> {
            assertThat(booking.bookingId()).isEqualTo(id);
            assertThat(booking.tickets()).isEqualTo(2);
            assertThat(booking.totalPrice()).isEqualByComparingTo("10300.00");
            assertThat(booking.bookedAt()).isNotNull();
            assertThat(booking.flight().id()).isEqualTo(flightId);
            assertThat(booking.flight().destination()).isEqualTo("Sylhet");
        });
        assertThat(bookings.findAll()).hasSize(2);
    }

    @Test
    void cancellingDeletesOnlyThatBooking() {
        // Bug B7: the old code deleted by (username, flight), removing every booking of the user on that flight.
        int first = bookings.create("demo", flightId, 1, new BigDecimal("5150.00"));
        int second = bookings.create("demo", flightId, 3, new BigDecimal("15450.00"));

        assertThat(bookings.delete(first)).isTrue();

        assertThat(bookings.findByUsername("demo")).extracting(BookingDetails::bookingId).containsExactly(second);
        assertThat(bookings.delete(first)).isFalse();
    }

    @Test
    void deletingAFlightRemovesItsBookings() {
        bookings.create("demo", flightId, 1, new BigDecimal("5150.00"));

        new JdbcFlightRepository(db).delete(flightId);

        assertThat(bookings.findAll()).isEmpty();
    }
}
