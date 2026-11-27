package airline.ticket.reservation.system.persistence.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.DepartureTimeSlot;
import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.FlightSearchCriteria;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcFlightRepositoryTest {

    private static final LocalDate DAY = LocalDate.of(2030, 1, 10);

    private TestDatabase db;
    private JdbcFlightRepository repository;

    @BeforeEach
    void setUp() {
        db = TestDatabase.create();
        repository = new JdbcFlightRepository(db);
    }

    @AfterEach
    void tearDown() throws SQLException {
        db.close();
    }

    @Test
    void insertedFlightCanBeReadBackWithAllFields() {
        Flight flight = TestDatabase.sampleFlight(DAY).stops(1).transitPoint("Chattogram").build();

        int id = repository.insert(flight);
        Flight loaded = repository.findById(id).orElseThrow();

        assertThat(loaded.id()).isEqualTo(id);
        assertThat(loaded).usingRecursiveComparison().ignoringFields("id").isEqualTo(flight);
    }

    @Test
    void searchMatchesRouteClassAndDateOnly() {
        int wanted = repository.insert(TestDatabase.sampleFlight(DAY).build());
        repository.insert(TestDatabase.sampleFlight(DAY.plusDays(1)).build());
        repository.insert(TestDatabase.sampleFlight(DAY).destination("Barishal").build());
        repository.insert(TestDatabase.sampleFlight(DAY).travelClass("Business Class").build());

        List<Flight> found = repository.search(criteria());

        assertThat(found).extracting(Flight::id).containsExactly(wanted);
    }

    @Test
    void filtersCanBeCombined() {
        int refundableNonStopMorning = repository.insert(TestDatabase.sampleFlight(DAY).build());
        repository.insert(TestDatabase.sampleFlight(DAY).refundable(false).build());
        repository.insert(TestDatabase.sampleFlight(DAY).stops(1).build());
        repository.insert(TestDatabase.sampleFlight(DAY).departureTime(LocalTime.of(19, 0)).build());

        List<Flight> found = repository.search(criteria()
                .withRefundable(true)
                .withStops(0)
                .withTimeSlot(DepartureTimeSlot.MORNING));

        assertThat(found).extracting(Flight::id).containsExactly(refundableNonStopMorning);
    }

    @Test
    void timeSlotBoundariesAreInclusive() {
        int sixAm = repository.insert(TestDatabase.sampleFlight(DAY).departureTime(LocalTime.of(6, 0)).build());
        int noon = repository.insert(TestDatabase.sampleFlight(DAY).departureTime(LocalTime.of(12, 0)).build());

        assertThat(repository.search(criteria().withTimeSlot(DepartureTimeSlot.MORNING)))
                .extracting(Flight::id).containsExactly(sixAm);
        assertThat(repository.search(criteria().withTimeSlot(DepartureTimeSlot.AFTERNOON)))
                .extracting(Flight::id).containsExactly(noon);
    }

    @Test
    void searchReturnsMoreThanTenFlights() {
        for (int i = 0; i < 12; i++) {
            repository.insert(TestDatabase.sampleFlight(DAY).build());
        }

        assertThat(repository.search(criteria())).hasSize(12);
    }

    @Test
    void updateAndDeleteChangeTheStoredFlight() {
        int id = repository.insert(TestDatabase.sampleFlight(DAY).build());

        repository.update(TestDatabase.sampleFlight(DAY).id(id).price(7777).refundable(false).build());
        Flight updated = repository.findById(id).orElseThrow();
        assertThat(updated.price()).isEqualTo(7777);
        assertThat(updated.refundable()).isFalse();

        repository.delete(id);
        assertThat(repository.findById(id)).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    private static FlightSearchCriteria criteria() {
        return FlightSearchCriteria.of("Dhaka", "Sylhet", "Economy Class", DAY);
    }
}
