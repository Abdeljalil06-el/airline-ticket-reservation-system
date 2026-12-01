package airline.ticket.reservation.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void addsAThreePercentConvenienceFeePerTicket() {
        PriceQuote quote = calculator.quote(5000, 1);

        assertThat(quote.baseFare()).isEqualByComparingTo("5000.00");
        assertThat(quote.convenienceFee()).isEqualByComparingTo("150.00");
        assertThat(quote.pricePerTicket()).isEqualByComparingTo("5150.00");
        assertThat(quote.total()).isEqualByComparingTo("5150.00");
    }

    @Test
    void totalIsPricePerTicketTimesTickets() {
        assertThat(calculator.quote(4500, 3).total()).isEqualByComparingTo("13905.00");
    }

    @Test
    void feeIsRoundedToTwoDecimals() {
        // 3% of 4999 = 149.97; of 333 = 9.99
        assertThat(calculator.quote(4999, 1).convenienceFee()).isEqualByComparingTo("149.97");
        assertThat(calculator.quote(333, 2).total()).isEqualByComparingTo("685.98");
    }

    @Test
    void ticketCountMustBeBetweenOneAndTheMaximum() {
        assertThat(calculator.quote(5000, PriceCalculator.MAX_TICKETS).tickets()).isEqualTo(PriceCalculator.MAX_TICKETS);
        assertThatThrownBy(() -> calculator.quote(5000, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculator.quote(5000, PriceCalculator.MAX_TICKETS + 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void baseFareCannotBeNegative() {
        assertThatThrownBy(() -> calculator.quote(-1, 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
