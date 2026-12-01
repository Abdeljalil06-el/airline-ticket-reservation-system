package airline.ticket.reservation.system.pricing;

/** The price prediction service could not be reached or returned an unusable answer. */
public class PredictionUnavailableException extends RuntimeException {

    public PredictionUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
