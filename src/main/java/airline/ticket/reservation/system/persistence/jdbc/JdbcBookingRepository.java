package airline.ticket.reservation.system.persistence.jdbc;

import airline.ticket.reservation.system.domain.BookingDetails;
import airline.ticket.reservation.system.persistence.BookingRepository;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import airline.ticket.reservation.system.persistence.DataAccessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link BookingRepository}. */
public final class JdbcBookingRepository implements BookingRepository {

    private static final String SELECT_DETAILS = "SELECT b.Booking_ID, b.Username, b.No_of_tickets, b.Total_price, "
            + "b.Date_Time, " + prefixed("f", JdbcFlightRepository.COLUMNS)
            + " FROM bookings b JOIN flight_details f ON b.Flight_ID = f.Flight_ID";

    private final ConnectionFactory connections;

    public JdbcBookingRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public int create(String username, int flightId, int tickets, BigDecimal totalPrice) {
        String sql = "INSERT INTO bookings (Username, Flight_ID, No_of_tickets, Total_price) VALUES (?, ?, ?, ?)";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setInt(2, flightId);
            ps.setInt(3, tickets);
            ps.setBigDecimal(4, totalPrice);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the booking", e);
        }
    }

    @Override
    public List<BookingDetails> findByUsername(String username) {
        return query(SELECT_DETAILS + " WHERE b.Username = ? ORDER BY b.Booking_ID", username);
    }

    @Override
    public List<BookingDetails> findAll() {
        return query(SELECT_DETAILS + " ORDER BY b.Booking_ID", null);
    }

    @Override
    public boolean delete(int bookingId) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM bookings WHERE Booking_ID = ?")) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Could not cancel booking " + bookingId, e);
        }
    }

    private List<BookingDetails> query(String sql, String username) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (username != null) {
                ps.setString(1, username);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<BookingDetails> bookings = new ArrayList<>();
                while (rs.next()) {
                    bookings.add(new BookingDetails(
                            rs.getInt("Booking_ID"),
                            rs.getString("Username"),
                            rs.getInt("No_of_tickets"),
                            rs.getBigDecimal("Total_price"),
                            rs.getTimestamp("Date_Time").toLocalDateTime(),
                            JdbcFlightRepository.mapFlight(rs)));
                }
                return bookings;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load bookings", e);
        }
    }

    private static String prefixed(String alias, String columns) {
        StringBuilder result = new StringBuilder();
        for (String column : columns.split(",")) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(alias).append('.').append(column.trim());
        }
        return result.toString();
    }
}
