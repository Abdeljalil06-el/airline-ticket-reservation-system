package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.pricing.PriceAdvice;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The widgets of one result card in {@link FlightBooking}. Replaces the 16 parallel arrays
 * ({@code id[]}, {@code nam[]}, {@code frm[]}, ...) that had to be kept in sync by index.
 */
record TicketPanelView(JPanel panel, JLabel id, JLabel name, JLabel from, JLabel to, JLabel travelClass,
                       JLabel date, JLabel departureTime, JLabel arrivalTime, JLabel arrivalDate,
                       JLabel stops, JLabel transitPoint, JLabel baggage, JLabel refundable, JLabel price,
                       JLabel advice, JButton select) {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color GREEN = new Color(0, 153, 0);
    private static final Color RED = new Color(204, 0, 0);
    private static final Color YELLOW = new Color(255, 204, 0);

    void show(Flight flight) {
        id.setText(String.valueOf(flight.id()));
        name.setText(flight.name());
        from.setText(flight.source());
        to.setText(flight.destination());
        travelClass.setText(flight.travelClass());
        date.setText(flight.departureDate().toString());
        departureTime.setText(flight.departureTime().format(TIME));
        arrivalTime.setText(flight.arrivalTime().format(TIME));
        arrivalDate.setText(flight.arrivalDate().toString());
        stops.setText(String.valueOf(flight.stops()));
        transitPoint.setText(flight.transitPoint());
        baggage.setText(flight.baggagePolicy());
        refundable.setText(flight.refundabilityLabel());
        price.setText(String.valueOf(flight.price()));
        advice.setText("Checking price trend...");
        advice.setForeground(Color.GRAY);
        select.setToolTipText(null);
        panel.setVisible(true);
    }

    void hide() {
        panel.setVisible(false);
    }

    void showAdvice(PriceAdvice result) {
        advice.setText(result.message());
        select.setToolTipText(result.tooltip());
        Color color = switch (result) {
            case BUY_NOW -> GREEN;
            case WAIT, DEPARTED -> RED;
            case AVERAGE -> YELLOW;
            case UNAVAILABLE -> Color.GRAY;
        };
        advice.setForeground(color);
        select.setBackground(color);
        select.setForeground(result == PriceAdvice.AVERAGE ? Color.BLACK : Color.WHITE);
    }
}
