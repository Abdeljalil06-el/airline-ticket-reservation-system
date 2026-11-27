package airline.ticket.reservation.system.persistence;

import java.sql.Connection;
import java.sql.SQLException;

/** Opens database connections. Repositories depend on this abstraction, not on DriverManager. */
@FunctionalInterface
public interface ConnectionFactory {

    Connection getConnection() throws SQLException;
}
