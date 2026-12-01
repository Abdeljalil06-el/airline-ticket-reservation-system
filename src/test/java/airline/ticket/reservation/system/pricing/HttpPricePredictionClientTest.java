package airline.ticket.reservation.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Runs the adapter against a tiny local HTTP server that plays the role of the Python service. */
class HttpPricePredictionClientTest {

    private static final PredictionRequest REQUEST =
            new PredictionRequest("Test Air", "Dhaka", "Sylhet", 1.25, 1, "Economy Class", "Peak", 12);

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendsTheModelFieldsAndReadsThePredictedPrice() throws IOException {
        AtomicReference<JSONObject> received = new AtomicReference<>();
        URI endpoint = startServer(200, "{\"predicted_price\": 5321.5}", received);

        double price = new HttpPricePredictionClient(endpoint, Duration.ofSeconds(2)).predict(REQUEST);

        assertThat(price).isEqualTo(5321.5);
        JSONObject json = received.get();
        assertThat(json.getString("Airline")).isEqualTo("Test Air");
        assertThat(json.getDouble("Duration (hrs)")).isEqualTo(1.25);
        assertThat(json.getInt("Stopovers")).isEqualTo(1);
        assertThat(json.getString("Seasonality")).isEqualTo("Peak");
        assertThat(json.getInt("Days Before Departure")).isEqualTo(12);
    }

    @Test
    void errorStatusMeansUnavailable() throws IOException {
        URI endpoint = startServer(500, "{\"error\": \"boom\"}", new AtomicReference<>());

        assertThatThrownBy(() -> new HttpPricePredictionClient(endpoint, Duration.ofSeconds(2)).predict(REQUEST))
                .isInstanceOf(PredictionUnavailableException.class);
    }

    @Test
    void unreachableServiceMeansUnavailable() {
        HttpPricePredictionClient client =
                new HttpPricePredictionClient(URI.create("http://127.0.0.1:1/predict"), Duration.ofMillis(500));

        assertThatThrownBy(() -> client.predict(REQUEST)).isInstanceOf(PredictionUnavailableException.class);
    }

    private URI startServer(int status, String body, AtomicReference<JSONObject> received) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/predict", exchange -> {
            received.set(new JSONObject(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/predict");
    }
}
