package airline.ticket.reservation.system.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ticket price rules in one place. Before the refactoring the 3% fee was computed in two screens
 * with different results (customer booking used a double, admin booking truncated to an int) and
 * the ticket limit was 4 in one screen and 8 in the other.
 */
public final class PriceCalculator {

    public static final BigDecimal CONVENIENCE_FEE_RATE = new BigDecimal("0.03");
    public static final int MAX_TICKETS = 4;

    public PriceQuote quote(int baseFare, int tickets) {
        if (baseFare < 0) {
            throw new IllegalArgumentException("Base fare cannot be negative");
        }
        if (tickets < 1 || tickets > MAX_TICKETS) {
            throw new IllegalArgumentException("Tickets must be between 1 and " + MAX_TICKETS);
        }
        BigDecimal base = money(BigDecimal.valueOf(baseFare));
        BigDecimal fee = money(base.multiply(CONVENIENCE_FEE_RATE));
        BigDecimal perTicket = base.add(fee);
        BigDecimal total = money(perTicket.multiply(BigDecimal.valueOf(tickets)));
        return new PriceQuote(base, fee, perTicket, tickets, total);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
