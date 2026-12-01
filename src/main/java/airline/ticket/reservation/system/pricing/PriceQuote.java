package airline.ticket.reservation.system.pricing;

import java.math.BigDecimal;

/** Price breakdown shown in the booking dialog and stored with the booking (BDT, 2 decimals). */
public record PriceQuote(
        BigDecimal baseFare,
        BigDecimal convenienceFee,
        BigDecimal pricePerTicket,
        int tickets,
        BigDecimal total) {
}
