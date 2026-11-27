package airline.ticket.reservation.system.persistence.jdbc;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.domain.FlightSearchCriteria;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import airline.ticket.reservation.system.persistence.DataAccessException;
import airline.ticket.reservation.system.persistence.FlightRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link FlightRepository}. */
public final class JdbcFlightRepository implements FlightRepository {

    static final String COLUMNS = "Flight_ID, Flight_Name, Source, Destination, Class, `Date`, Departure_Time, "
            + "Arrival_Time, Arrival_Date, No_of_Stops, Transitional_Point, Baggage_Policy, Refundability, Price, "
            + "Journey_Time, Source_Country, Destination_Country, `Journey_Time(txt)`, Flight_Model, "
            + "DepartAirportName, DepartTerminal, ArrivalAirportName, ArrivalTerminal";

    private static final String INSERT = "INSERT INTO flight_details (Flight_Name, Source, Destination, Class, `Date`, "
            + "Departure_Time, Arrival_Time, Arrival_Date, No_of_Stops, Transitional_Point, Baggage_Policy, "
            + "Refundability, Price, Journey_Time, Source_Country, Destination_Country, `Journey_Time(txt)`, "
            + "Flight_Model, DepartAirportName, DepartTerminal, ArrivalAirportName, ArrivalTerminal) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    private static final String UPDATE = "UPDATE flight_details SET Flight_Name=?, Source=?, Destination=?, Class=?, "
            + "`Date`=?, Departure_Time=?, Arrival_Time=?, Arrival_Date=?, No_of_Stops=?, Transitional_Point=?, "
            + "Baggage_Policy=?, Refundability=?, Price=?, Journey_Time=?, Source_Country=?, Destination_Country=?, "
            + "`Journey_Time(txt)`=?, Flight_Model=?, DepartAirportName=?, DepartTerminal=?, ArrivalAirportName=?, "
            + "ArrivalTerminal=? WHERE Flight_ID=?";

    private final ConnectionFactory connections;

    public JdbcFlightRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public List<Flight> search(FlightSearchCriteria criteria) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM flight_details "
                + "WHERE Source = ? AND Destination = ? AND Class = ? AND `Date` = ?");
        List<Object> params = new ArrayList<>(List.of(
                criteria.source(), criteria.destination(), criteria.travelClass(), Date.valueOf(criteria.date())));

        criteria.refundable().ifPresent(refundable -> {
            sql.append(" AND Refundability = ?");
            params.add(refundable ? "Yes" : "No");
        });
        criteria.stops().ifPresent(stops -> {
            sql.append(" AND No_of_Stops = ?");
            params.add(stops);
        });
        criteria.timeSlot().ifPresent(slot -> {
            sql.append(" AND Departure_Time BETWEEN ? AND ?");
            params.add(Time.valueOf(slot.start()));
            params.add(Time.valueOf(slot.end()));
        });
        sql.append(" ORDER BY Flight_ID");

        return query(sql.toString(), params);
    }

    @Override
    public Optional<Flight> findById(int flightId) {
        List<Flight> found = query("SELECT " + COLUMNS + " FROM flight_details WHERE Flight_ID = ?", List.of(flightId));
        return found.stream().findFirst();
    }

    @Override
    public List<Flight> findAll() {
        return query("SELECT " + COLUMNS + " FROM flight_details ORDER BY Flight_ID", List.of());
    }

    @Override
    public int insert(Flight flight) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bindFlight(ps, flight);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the flight", e);
        }
    }

    @Override
    public void update(Flight flight) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            int next = bindFlight(ps, flight);
            ps.setInt(next, flight.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update flight " + flight.id(), e);
        }
    }

    @Override
    public void delete(int flightId) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM flight_details WHERE Flight_ID = ?")) {
            ps.setInt(1, flightId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete flight " + flightId, e);
        }
    }

    private List<Flight> query(String sql, List<Object> params) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Flight> flights = new ArrayList<>();
                while (rs.next()) {
                    flights.add(mapFlight(rs));
                }
                return flights;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load flights", e);
        }
    }

    /** Binds the 22 data columns in INSERT/UPDATE order and returns the next parameter index. */
    private static int bindFlight(PreparedStatement ps, Flight f) throws SQLException {
        int i = 1;
        ps.setString(i++, f.name());
        ps.setString(i++, f.source());
        ps.setString(i++, f.destination());
        ps.setString(i++, f.travelClass());
        ps.setDate(i++, Date.valueOf(f.departureDate()));
        ps.setTime(i++, Time.valueOf(f.departureTime()));
        ps.setTime(i++, Time.valueOf(f.arrivalTime()));
        ps.setDate(i++, Date.valueOf(f.arrivalDate()));
        ps.setInt(i++, f.stops());
        ps.setString(i++, f.transitPoint());
        ps.setString(i++, f.baggagePolicy());
        ps.setString(i++, f.refundabilityLabel());
        ps.setInt(i++, f.price());
        ps.setDouble(i++, f.journeyHours());
        ps.setString(i++, f.sourceCountry());
        ps.setString(i++, f.destinationCountry());
        ps.setString(i++, f.journeyTimeText());
        ps.setString(i++, f.model());
        ps.setString(i++, f.departAirport());
        ps.setInt(i++, f.departTerminal());
        ps.setString(i++, f.arrivalAirport());
        ps.setInt(i++, f.arrivalTerminal());
        return i;
    }

    /** Maps one row by column name (the old code used column numbers such as rs.getString(14)). */
    static Flight mapFlight(ResultSet rs) throws SQLException {
        return Flight.builder()
                .id(rs.getInt("Flight_ID"))
                .name(rs.getString("Flight_Name"))
                .source(rs.getString("Source"))
                .destination(rs.getString("Destination"))
                .travelClass(rs.getString("Class"))
                .departureDate(rs.getDate("Date").toLocalDate())
                .departureTime(rs.getTime("Departure_Time").toLocalTime())
                .arrivalTime(rs.getTime("Arrival_Time").toLocalTime())
                .arrivalDate(rs.getDate("Arrival_Date").toLocalDate())
                .stops(rs.getInt("No_of_Stops"))
                .transitPoint(nullToEmpty(rs.getString("Transitional_Point")))
                .baggagePolicy(rs.getString("Baggage_Policy"))
                .refundable("Yes".equalsIgnoreCase(rs.getString("Refundability")))
                .price(rs.getInt("Price"))
                .journeyHours(rs.getDouble("Journey_Time"))
                .sourceCountry(rs.getString("Source_Country"))
                .destinationCountry(rs.getString("Destination_Country"))
                .journeyTimeText(rs.getString("Journey_Time(txt)"))
                .model(rs.getString("Flight_Model"))
                .departAirport(rs.getString("DepartAirportName"))
                .departTerminal(rs.getInt("DepartTerminal"))
                .arrivalAirport(rs.getString("ArrivalAirportName"))
                .arrivalTerminal(rs.getInt("ArrivalTerminal"))
                .build();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
