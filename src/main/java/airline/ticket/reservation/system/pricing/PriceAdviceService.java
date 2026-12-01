package airline.ticket.reservation.system.pricing;

import airline.ticket.reservation.system.domain.Flight;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds the buy/wait advice for a flight: asks the prediction model what the price would be if
 * bought on each remaining day, then lets {@link PriceAdvisor} compare. Extracted from
 * FlightBooking, where this ran on the Swing UI thread and read the duration from the wrong column.
 */
public final class PriceAdviceService {

    private final PricePredictionClient client;
    private final SeasonCalendar seasons;
    private final Clock clock;
    private final PriceAdvisor advisor = new PriceAdvisor();

    public PriceAdviceService(PricePredictionClient client, SeasonCalendar seasons, Clock clock) {
        this.client = client;
        this.seasons = seasons;
        this.clock = clock;
    }

    public PriceAdvice adviseFor(Flight flight) {
        long daysUntilDeparture = ChronoUnit.DAYS.between(LocalDate.now(clock), flight.departureDate());
        if (daysUntilDeparture <= 0) {
            return PriceAdvice.DEPARTED;
        }
        String season = seasons.seasonOf(flight.departureDate());
        List<Double> predictions = new ArrayList<>();
        try {
            for (int daysBefore = (int) daysUntilDeparture; daysBefore >= 1; daysBefore--) {
                predictions.add(client.predict(requestFor(flight, season, daysBefore)));
            }
        } catch (PredictionUnavailableException e) {
            return PriceAdvice.UNAVAILABLE;
        }
        return advisor.advise(flight.price(), predictions);
    }

    private static PredictionRequest requestFor(Flight flight, String season, int daysBefore) {
        return new PredictionRequest(flight.name(), flight.source(), flight.destination(), flight.journeyHours(),
                flight.stops(), flight.travelClass(), season, daysBefore);
    }
}
