package airline.ticket.reservation.system.persistence;

import airline.ticket.reservation.system.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a new JDBC connection for each call, using the configured URL and credentials. */
public final class DriverManagerConnectionFactory implements ConnectionFactory {

    private final DatabaseConfig config;

    public DriverManagerConnectionFactory(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.url(), config.user(), config.password());
    }
}
