package airline.ticket.reservation.system.pricing;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Adapter between {@link PricePredictionClient} and the Python Flask service ({@code POST /predict}).
 * It converts a {@link PredictionRequest} to the JSON field names the model was trained with, and
 * adds timeouts (the old code had none, so a slow service froze the whole window).
 */
public final class HttpPricePredictionClient implements PricePredictionClient {

    public static final URI DEFAULT_ENDPOINT = URI.create("http://127.0.0.1:5000/predict");

    private final URI endpoint;
    private final Duration timeout;
    private final HttpClient http;

    public HttpPricePredictionClient(URI endpoint, Duration timeout) {
        this.endpoint = endpoint;
        this.timeout = timeout;
        this.http = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public double predict(PredictionRequest request) {
        HttpRequest httpRequest = HttpRequest.newBuilder(endpoint)
                .timeout(timeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(request).toString()))
                .build();
        try {
            HttpResponse<String> response = http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new PredictionUnavailableException("Prediction service answered HTTP " + response.statusCode(), null);
            }
            return new JSONObject(response.body()).getDouble("predicted_price");
        } catch (IOException | JSONException e) {
            throw new PredictionUnavailableException("Prediction service unavailable: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PredictionUnavailableException("Prediction interrupted", e);
        }
    }

    static JSONObject toJson(PredictionRequest request) {
        JSONObject json = new JSONObject();
        json.put("Airline", request.airline());
        json.put("Source", request.source());
        json.put("Destination", request.destination());
        json.put("Duration (hrs)", request.durationHours());
        json.put("Stopovers", request.stopovers());
        json.put("Class", request.travelClass());
        json.put("Seasonality", request.season());
        json.put("Days Before Departure", request.daysBeforeDeparture());
        return json;
    }
}
