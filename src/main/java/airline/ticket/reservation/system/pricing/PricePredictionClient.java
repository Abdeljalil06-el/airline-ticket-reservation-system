package airline.ticket.reservation.system.pricing;

/**
 * Predicts a ticket price. The application depends on this interface; the HTTP/JSON details of
 * the external Python service are hidden in {@link HttpPricePredictionClient} (Adapter pattern).
 */
@FunctionalInterface
public interface PricePredictionClient {

    /** @throws PredictionUnavailableException if no prediction can be obtained */
    double predict(PredictionRequest request);
}
