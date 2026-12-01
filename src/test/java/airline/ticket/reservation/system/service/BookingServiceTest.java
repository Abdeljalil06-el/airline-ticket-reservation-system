package airline.ticket.reservation.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.persistence.BookingRepository;
import airline.ticket.reservation.system.persistence.FlightRepository;
import airline.ticket.reservation.system.persistence.UserRepository;
import airline.ticket.reservation.system.pricing.PriceCalculator;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {

    private static final Flight FLIGHT = Flight.builder().id(42).price(5000).build();

    private final BookingRepository bookings = mock(BookingRepository.class);
    private final FlightRepository flights = mock(FlightRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private BookingService service;

    @BeforeEach
    void setUp() {
        service = new BookingService(bookings, flights, users, new PriceCalculator());
    }

    @Test
    void bookingStoresTheFlightShownOnScreenWithTheCalculatedTotal() {
        when(bookings.create("demo", 42, 2, new BigDecimal("10300.00"))).thenReturn(7);

        assertThat(service.book("demo", FLIGHT, 2)).isEqualTo(7);
    }

    @Test
    void tooManyTicketsAreRejectedBeforeAnythingIsSaved() {
        assertThatThrownBy(() -> service.book("demo", FLIGHT, PriceCalculator.MAX_TICKETS + 1))
                .isInstanceOf(IllegalArgumentException.class);
        verify(bookings, never()).create(anyString(), anyInt(), anyInt(), any());
    }

    @Test
    void adminBookingForAnUnknownCustomerIsMarkedAsAdmin() {
        when(flights.findById(42)).thenReturn(Optional.of(FLIGHT));
        when(users.exists("walk-in")).thenReturn(false);
        when(users.exists("demo")).thenReturn(true);

        service.bookOnBehalfOf("walk-in", 42, 1);
        service.bookOnBehalfOf("demo", 42, 1);

        verify(bookings).create("walk-in(Admin)", 42, 1, new BigDecimal("5150.00"));
        verify(bookings).create("demo", 42, 1, new BigDecimal("5150.00"));
    }

    @Test
    void adminBookingForAnUnknownFlightFails() {
        when(flights.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.bookOnBehalfOf("demo", 99, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cancelDelegatesToTheRepositoryById() {
        when(bookings.delete(7)).thenReturn(true);

        assertThat(service.cancel(7)).isTrue();
    }
}
