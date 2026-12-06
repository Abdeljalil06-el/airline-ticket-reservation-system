package airline.ticket.reservation.system;

import airline.ticket.reservation.system.config.DatabaseConfig;
import airline.ticket.reservation.system.domain.UserSession;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import airline.ticket.reservation.system.persistence.DriverManagerConnectionFactory;
import airline.ticket.reservation.system.persistence.FlightRepository;
import airline.ticket.reservation.system.persistence.UserRepository;
import airline.ticket.reservation.system.persistence.jdbc.JdbcAdminRepository;
import airline.ticket.reservation.system.persistence.jdbc.JdbcBookingRepository;
import airline.ticket.reservation.system.persistence.jdbc.JdbcFlightRepository;
import airline.ticket.reservation.system.persistence.jdbc.JdbcUserRepository;
import airline.ticket.reservation.system.pricing.HolidaySeasonManager;
import airline.ticket.reservation.system.pricing.HttpPricePredictionClient;
import airline.ticket.reservation.system.pricing.PriceAdviceService;
import airline.ticket.reservation.system.pricing.PriceCalculator;
import airline.ticket.reservation.system.service.AuthService;
import airline.ticket.reservation.system.service.BookingService;
import airline.ticket.reservation.system.service.FlightSearchService;
import airline.ticket.reservation.system.service.PasswordHasher;
import airline.ticket.reservation.system.service.RememberMeStore;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;

/**
 * Composition root: creates every service once and wires the dependencies together.
 * Screens receive this object in their constructor instead of opening their own database
 * connections or reading a static session.
 */
public final class AppContext {

    private final UserSession session = new UserSession();
    private final FlightRepository flights;
    private final UserRepository users;
    private final AuthService auth;
    private final FlightSearchService flightSearch;
    private final BookingService bookings;
    private final PriceAdviceService priceAdvice;
    private final RememberMeStore rememberMe = new RememberMeStore(Path.of("login.properties"));

    public AppContext(ConnectionFactory connections, PriceAdviceService priceAdvice) {
        this.flights = new JdbcFlightRepository(connections);
        this.users = new JdbcUserRepository(connections);
        this.auth = new AuthService(users, new JdbcAdminRepository(connections), new PasswordHasher(), session);
        this.flightSearch = new FlightSearchService(flights);
        this.bookings = new BookingService(new JdbcBookingRepository(connections), flights, users, new PriceCalculator());
        this.priceAdvice = priceAdvice;
    }

    /** Production wiring; settings can be overridden with environment variables (see README). */
    public static AppContext fromEnvironment() {
        Map<String, String> env = System.getenv();
        ConnectionFactory connections = new DriverManagerConnectionFactory(DatabaseConfig.fromEnvironment());
        URI predictionUrl = URI.create(env.getOrDefault("PREDICTION_URL", HttpPricePredictionClient.DEFAULT_ENDPOINT.toString()));
        Path holidays = Path.of(env.getOrDefault("HOLIDAY_CALENDAR", "data/Holiday_Calendar.csv"));
        PriceAdviceService priceAdvice = new PriceAdviceService(
                new HttpPricePredictionClient(predictionUrl, Duration.ofSeconds(3)),
                HolidaySeasonManager.fromFile(holidays),
                Clock.systemDefaultZone());
        return new AppContext(connections, priceAdvice);
    }

    public UserSession session() {
        return session;
    }

    public FlightRepository flights() {
        return flights;
    }

    public UserRepository users() {
        return users;
    }

    public AuthService auth() {
        return auth;
    }

    public FlightSearchService flightSearch() {
        return flightSearch;
    }

    public BookingService bookings() {
        return bookings;
    }

    public PriceAdviceService priceAdvice() {
        return priceAdvice;
    }

    public RememberMeStore rememberMe() {
        return rememberMe;
    }
}
