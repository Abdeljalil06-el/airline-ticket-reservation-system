package airline.ticket.reservation.system.persistence;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.FlightSearchCriteria;
import java.util.List;
import java.util.Optional;

/** Access to the flight_details table (Repository pattern). */
public interface FlightRepository {

    /** Flights matching the route, class, date and optional filters, ordered by id. */
    List<Flight> search(FlightSearchCriteria criteria);

    Optional<Flight> findById(int flightId);

    List<Flight> findAll();

    /** Inserts a new flight and returns its generated id. */
    int insert(Flight flight);

    void update(Flight flight);

    void delete(int flightId);
}
