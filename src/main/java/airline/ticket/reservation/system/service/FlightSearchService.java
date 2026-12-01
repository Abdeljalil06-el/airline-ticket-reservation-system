package airline.ticket.reservation.system.service;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.FlightSearchCriteria;
import airline.ticket.reservation.system.persistence.FlightRepository;
import java.util.List;

/** Finds flights for the search screen: filtering is done by the repository, ordering by the SortOrder strategy. */
public final class FlightSearchService {

    private final FlightRepository flights;

    public FlightSearchService(FlightRepository flights) {
        this.flights = flights;
    }

    public List<Flight> search(FlightSearchCriteria criteria) {
        return flights.search(criteria).stream()
                .sorted(criteria.sortOrder().comparator())
                .toList();
    }

    public boolean hasFlights(FlightSearchCriteria criteria) {
        return !flights.search(criteria).isEmpty();
    }
}
