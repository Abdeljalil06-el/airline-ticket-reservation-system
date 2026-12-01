package airline.ticket.reservation.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.Flight;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PriceAdviceServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2030, 3, 1);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private final List<PredictionRequest> requests = new ArrayList<>();

    @Test
    void asksForOnePredictionPerDayLeftBeforeDeparture() {
        PriceAdviceService service = new PriceAdviceService(recording(6000), date -> "Peak", CLOCK);

        PriceAdvice advice = service.adviseFor(flight(TODAY.plusDays(3), 5000));

        assertThat(advice).isEqualTo(PriceAdvice.BUY_NOW);
        assertThat(requests).extracting(PredictionRequest::daysBeforeDeparture).containsExactly(3, 2, 1);
        assertThat(requests).allSatisfy(r -> assertThat(r.season()).isEqualTo("Peak"));
    }

    @Test
    void sendsTheJourneyDurationToTheModel() {
        // Bug B3: the old code read the duration from the baggage column ("20 Kg"), so it was always 0.
        PriceAdviceService service = new PriceAdviceService(recording(5000), date -> "Regular", CLOCK);

        service.adviseFor(flight(TODAY.plusDays(1), 5000));

        assertThat(requests).singleElement().satisfies(r -> {
            assertThat(r.durationHours()).isEqualTo(1.25);
            assertThat(r.stopovers()).isEqualTo(1);
            assertThat(r.airline()).isEqualTo("Test Air");
            assertThat(r.travelClass()).isEqualTo("Economy Class");
        });
    }

    @Test
    void departedWhenTheFlightIsTodayOrInThePast() {
        PriceAdviceService service = new PriceAdviceService(recording(5000), date -> "Regular", CLOCK);

        assertThat(service.adviseFor(flight(TODAY, 5000))).isEqualTo(PriceAdvice.DEPARTED);
        assertThat(service.adviseFor(flight(TODAY.minusDays(2), 5000))).isEqualTo(PriceAdvice.DEPARTED);
        assertThat(requests).isEmpty();
    }

    @Test
    void unavailableWhenThePredictionServiceFails() {
        PricePredictionClient failing = request -> {
            requests.add(request);
            throw new PredictionUnavailableException("service down", null);
        };
        PriceAdviceService service = new PriceAdviceService(failing, date -> "Regular", CLOCK);

        assertThat(service.adviseFor(flight(TODAY.plusDays(30), 5000))).isEqualTo(PriceAdvice.UNAVAILABLE);
        assertThat(requests).hasSize(1); // stops at the first failure instead of trying 30 times
    }

    private PricePredictionClient recording(double predictedPrice) {
        return request -> {
            requests.add(request);
            return predictedPrice;
        };
    }

    private static Flight flight(LocalDate date, int price) {
        return Flight.builder().id(1).name("Test Air").source("Dhaka").destination("Sylhet")
                .travelClass("Economy Class").departureDate(date).departureTime(LocalTime.of(9, 0))
                .stops(1).journeyHours(1.25).baggagePolicy("20 Kg").price(price).build();
    }
}
