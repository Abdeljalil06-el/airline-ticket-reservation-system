package airline.ticket.reservation.system.persistence.jdbc;

import airline.ticket.reservation.system.domain.UserProfile;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import airline.ticket.reservation.system.persistence.DataAccessException;
import airline.ticket.reservation.system.persistence.UserRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** JDBC implementation of {@link UserRepository}. */
public final class JdbcUserRepository implements UserRepository {

    private final ConnectionFactory connections;

    public JdbcUserRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public boolean exists(String username) {
        return hasRow("SELECT 1 FROM user_details WHERE UserName = ?", username);
    }

    @Override
    public boolean passportExists(String passportNo) {
        return hasRow("SELECT 1 FROM user_details WHERE PassportNo = ?", passportNo);
    }

    @Override
    public Optional<UserProfile> findByUsername(String username) {
        String sql = "SELECT UserName, FirstName, LastName, Gender, DateOfBirth, Country, ContactNo, PassportNo "
                + "FROM user_details WHERE UserName = ?";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UserProfile(
                        rs.getString("UserName"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("Gender"),
                        rs.getDate("DateOfBirth").toLocalDate(),
                        rs.getString("Country"),
                        rs.getString("ContactNo"),
                        rs.getString("PassportNo")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load user " + username, e);
        }
    }

    @Override
    public void create(UserProfile profile, String passwordHash) {
        String sql = "INSERT INTO user_details (UserName, FirstName, LastName, Gender, DateOfBirth, Country, "
                + "ContactNo, PassportNo, Password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, profile.username());
            ps.setString(2, profile.firstName());
            ps.setString(3, profile.lastName());
            ps.setString(4, profile.gender());
            ps.setDate(5, Date.valueOf(profile.dateOfBirth()));
            ps.setString(6, profile.country());
            ps.setString(7, profile.contactNo());
            ps.setString(8, profile.passportNo());
            ps.setString(9, passwordHash);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the account", e);
        }
    }

    @Override
    public void updateProfile(UserProfile profile) {
        String sql = "UPDATE user_details SET FirstName = ?, LastName = ?, Gender = ?, DateOfBirth = ?, "
                + "Country = ?, ContactNo = ?, PassportNo = ? WHERE UserName = ?";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, profile.firstName());
            ps.setString(2, profile.lastName());
            ps.setString(3, profile.gender());
            ps.setDate(4, Date.valueOf(profile.dateOfBirth()));
            ps.setString(5, profile.country());
            ps.setString(6, profile.contactNo());
            ps.setString(7, profile.passportNo());
            ps.setString(8, profile.username());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the profile", e);
        }
    }

    @Override
    public Optional<String> findPasswordHash(String username) {
        String sql = "SELECT Password FROM user_details WHERE UserName = ?";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.ofNullable(rs.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the password", e);
        }
    }

    @Override
    public void updatePasswordHash(String username, String passwordHash) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE user_details SET Password = ? WHERE UserName = ?")) {
            ps.setString(1, passwordHash);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the password", e);
        }
    }

    private boolean hasRow(String sql, String value) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not query user_details", e);
        }
    }
}
