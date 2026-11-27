package airline.ticket.reservation.system.config;

import java.util.Map;
import java.util.Objects;

/**
 * Database connection settings, read from environment variables.
 * Before the refactoring the same URL, user and password were hard-coded 33 times in 9 classes.
 */
public record DatabaseConfig(String url, String user, String password) {

    public static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/horizon";
    public static final String DEFAULT_USER = "root";
    public static final String DEFAULT_PASSWORD = "";

    public DatabaseConfig {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(password, "password");
    }

    /** Uses DB_URL, DB_USER and DB_PASSWORD when set, otherwise the XAMPP / docker-compose defaults. */
    public static DatabaseConfig fromEnvironment() {
        return fromMap(System.getenv());
    }

    static DatabaseConfig fromMap(Map<String, String> env) {
        return new DatabaseConfig(
                env.getOrDefault("DB_URL", DEFAULT_URL),
                env.getOrDefault("DB_USER", DEFAULT_USER),
                env.getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD));
    }
}
