package airline.ticket.reservation.system.pricing;

/** Input of the price prediction model for one simulated purchase day. */
public record PredictionRequest(
        String airline,
        String source,
        String destination,
        double durationHours,
        int stopovers,
        String travelClass,
        String season,
        int daysBeforeDeparture) {
}
