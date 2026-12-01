package airline.ticket.reservation.system.pricing;

import java.util.Collection;

/**
 * Decides whether to buy now or wait, by comparing today's price with the predicted prices for
 * the remaining days. Pure logic (no network, no UI), extracted from FlightBooking unchanged.
 */
public final class PriceAdvisor {

    /** Prices within 3% of each other are considered the same. */
    static final double TOLERANCE = 0.97;

    public PriceAdvice advise(double todayPrice, Collection<Double> predictedPrices) {
        boolean todayIsClearlyCheapest = predictedPrices.stream()
                .noneMatch(predicted -> todayPrice >= predicted * TOLERANCE);
        if (todayIsClearlyCheapest) {
            return PriceAdvice.BUY_NOW;
        }
        boolean cheaperPriceExpected = predictedPrices.stream()
                .anyMatch(predicted -> predicted <= todayPrice * TOLERANCE);
        return cheaperPriceExpected ? PriceAdvice.WAIT : PriceAdvice.AVERAGE;
    }
}
