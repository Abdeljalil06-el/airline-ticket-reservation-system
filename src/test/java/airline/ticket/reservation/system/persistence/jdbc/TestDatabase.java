package airline.ticket.reservation.system.persistence.jdbc;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.persistence.ConnectionFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** A fresh in-memory H2 database (MySQL mode) with the application schema, one per test. */
final class TestDatabase implements ConnectionFactory {

    private final String url;
    private final Connection keepAlive;

    private TestDatabase() throws SQLException {
        this.url = "jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE";
        this.keepAlive = DriverManager.getConnection(url);
    }

    static TestDatabase create() {
        try {
            TestDatabase db = new TestDatabase();
            db.runScript("/schema-h2.sql");
            return db;
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Could not create the test database", e);
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    void execute(String sql) {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    void close() throws SQLException {
        keepAlive.close();
    }

    private void runScript(String resource) throws IOException, SQLException {
        try (InputStream in = TestDatabase.class.getResourceAsStream(resource);
             Connection con = getConnection();
             Statement st = con.createStatement()) {
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : script.split(";")) {
                String withoutComments = sql.replaceAll("(?m)^--.*$", "").trim();
                if (!withoutComments.isEmpty()) {
                    st.execute(withoutComments);
                }
            }
        }
    }

    /** A complete flight Dhaka -> Sylhet, Economy, ready to be customised and inserted. */
    static Flight.Builder sampleFlight(LocalDate date) {
        return Flight.builder()
                .name("Test Air")
                .source("Dhaka")
                .destination("Sylhet")
                .travelClass("Economy Class")
                .departureDate(date)
                .departureTime(LocalTime.of(9, 0))
                .arrivalDate(date)
                .arrivalTime(LocalTime.of(10, 0))
                .stops(0)
                .transitPoint("")
                .baggagePolicy("20 Kg")
                .refundable(true)
                .price(5000)
                .journeyHours(1.0)
                .sourceCountry("Bangladesh")
                .destinationCountry("Bangladesh")
                .journeyTimeText("01 hour 00 minute")
                .model("ATR 72")
                .departAirport("Hazrat Shahjalal International Airport")
                .departTerminal(2)
                .arrivalAirport("Osmani International Airport")
                .arrivalTerminal(1);
    }
}
