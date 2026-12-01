package airline.ticket.reservation.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.FlightSearchCriteria;
import airline.ticket.reservation.system.domain.SortOrder;
import airline.ticket.reservation.system.persistence.FlightRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlightSearchServiceTest {

    private static final LocalDate DAY = LocalDate.of(2030, 1, 10);
    private static final FlightSearchCriteria CRITERIA = FlightSearchCriteria.of("Dhaka", "Sylhet", "Economy Class", DAY);

    // id, price, journey hours, departure hour
    private final Flight a = flight(1, 6000, 1.5, 9);
    private final Flight b = flight(2, 4000, 2.5, 7);
    private final Flight c = flight(3, 5000, 1.0, 18);

    private final FlightRepository repository = mock(FlightRepository.class);
    private FlightSearchService service;

    @BeforeEach
    void setUp() {
        service = new FlightSearchService(repository);
    }

    @Test
    void defaultOrderIsTheOrderFlightsWereEntered() {
        when(repository.search(CRITERIA)).thenReturn(List.of(c, a, b));

        assertThat(service.search(CRITERIA)).containsExactly(a, b, c);
    }

    @Test
    void eachSortOrderUsesItsOwnComparison() {
        assertOrder(SortOrder.CHEAPEST, b, c, a);
        assertOrder(SortOrder.FASTEST, c, a, b);
        assertOrder(SortOrder.EARLIEST, b, a, c);
    }

    @Test
    void sortingIsAppliedTogetherWithFilters() {
        // The old screen could either filter or sort, never both.
        FlightSearchCriteria refundableCheapest = CRITERIA.withRefundable(true).withSortOrder(SortOrder.CHEAPEST);
        when(repository.search(refundableCheapest)).thenReturn(List.of(a, c));

        assertThat(service.search(refundableCheapest)).containsExactly(c, a);
    }

    @Test
    void hasFlightsTellsWhetherTheRouteHasAnyFlightThatDay() {
        when(repository.search(CRITERIA)).thenReturn(List.of(a));
        FlightSearchCriteria otherDay = FlightSearchCriteria.of("Dhaka", "Sylhet", "Economy Class", DAY.plusDays(1));
        when(repository.search(otherDay)).thenReturn(List.of());

        assertThat(service.hasFlights(CRITERIA)).isTrue();
        assertThat(service.hasFlights(otherDay)).isFalse();
    }

    private void assertOrder(SortOrder order, Flight... expected) {
        FlightSearchCriteria criteria = CRITERIA.withSortOrder(order);
        when(repository.search(criteria)).thenReturn(List.of(a, b, c));

        assertThat(service.search(criteria)).containsExactly(expected);
    }

    private static Flight flight(int id, int price, double hours, int departureHour) {
        return Flight.builder().id(id).price(price).journeyHours(hours)
                .departureDate(DAY).departureTime(LocalTime.of(departureHour, 0)).build();
    }
}
