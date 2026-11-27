package airline.ticket.reservation.system.persistence.jdbc;

import airline.ticket.reservation.system.persistence.AdminRepository;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import airline.ticket.reservation.system.persistence.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** JDBC implementation of {@link AdminRepository}. */
public final class JdbcAdminRepository implements AdminRepository {

    private final ConnectionFactory connections;

    public JdbcAdminRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public Optional<String> findPasswordHash(String employeeId) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT Password FROM employee_login WHERE Emp_ID = ?")) {
            ps.setString(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.ofNullable(rs.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the employee login", e);
        }
    }

    @Override
    public void updatePasswordHash(String employeeId, String passwordHash) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE employee_login SET Password = ? WHERE Emp_ID = ?")) {
            ps.setString(1, passwordHash);
            ps.setString(2, employeeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the employee password", e);
        }
    }
}
