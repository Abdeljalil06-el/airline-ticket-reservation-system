package airline.ticket.reservation.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Characterization tests: the rules below are exactly those of the original FlightBooking code. */
class PriceAdvisorTest {

    private final PriceAdvisor advisor = new PriceAdvisor();

    @Test
    void buyNowWhenTodayIsMoreThanThreePercentCheaperThanEveryPrediction() {
        assertThat(advisor.advise(5000, List.of(5300.0, 5600.0, 6000.0))).isEqualTo(PriceAdvice.BUY_NOW);
    }

    @Test
    void waitWhenSomePredictionIsMoreThanThreePercentCheaperThanToday() {
        assertThat(advisor.advise(5000, List.of(5100.0, 4800.0, 5400.0))).isEqualTo(PriceAdvice.WAIT);
    }

    @Test
    void averageWhenPredictionsStayWithinThreePercent() {
        assertThat(advisor.advise(5000, List.of(5050.0, 4950.0, 5100.0))).isEqualTo(PriceAdvice.AVERAGE);
    }

    @Test
    void thresholdsAreThreePercentInclusive() {
        // today >= predicted * 0.97 means "not clearly the best"
        assertThat(advisor.advise(970, List.of(1000.0))).isEqualTo(PriceAdvice.AVERAGE);
        assertThat(advisor.advise(969, List.of(1000.0))).isEqualTo(PriceAdvice.BUY_NOW);
        // predicted <= today * 0.97 means "a better price is coming"
        assertThat(advisor.advise(1000, List.of(970.0))).isEqualTo(PriceAdvice.WAIT);
        assertThat(advisor.advise(1000, List.of(971.0))).isEqualTo(PriceAdvice.AVERAGE);
    }
}
