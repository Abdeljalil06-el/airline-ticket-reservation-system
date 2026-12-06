package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.AppContext;
import airline.ticket.reservation.system.domain.BookingDetails;
import airline.ticket.reservation.system.persistence.DataAccessException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MyBookings extends JFrame {

    private JPanel bookingsPanel;
    private JScrollPane scrollPane;
    private final AppContext app;
    private final String username;

    public MyBookings(AppContext app) {
        this.app = app;
        this.username = app.session().requireUsername();
        setTitle("My Bookings");
        setSize(1000, 500);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        bookingsPanel = new JPanel();
        bookingsPanel.setLayout(new BoxLayout(bookingsPanel, BoxLayout.Y_AXIS));
        bookingsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bookingsPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(bookingsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Fixed height panel for scrollPane (1/4 of frame height)
        int fixedHeight = getHeight() / 4;
        JPanel fixedHeightPanel = new JPanel(new BorderLayout());
        fixedHeightPanel.setPreferredSize(new Dimension(getWidth() - 40, fixedHeight));
        fixedHeightPanel.add(scrollPane, BorderLayout.CENTER);

        loadBookings();

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setBackground(new Color(100, 100, 100));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(100, 35));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.add(backButton);

        JPanel container = new JPanel(new BorderLayout());
        container.add(fixedHeightPanel, BorderLayout.CENTER);
        container.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(container);

        backButton.addActionListener(e -> {
            dispose();
            new MainPage(app).setVisible(true);
        });

        setVisible(true);
    }

    private void loadBookings() {
        bookingsPanel.removeAll();
        List<BookingDetails> bookings = fetchBookings();

        if (bookings.isEmpty()) {
            JLabel emptyLabel = new JLabel("No bookings found.");
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 18));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            bookingsPanel.setLayout(new BorderLayout());
            bookingsPanel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            bookingsPanel.setLayout(new BoxLayout(bookingsPanel, BoxLayout.Y_AXIS));
            for (BookingDetails booking : bookings) {
                bookingsPanel.add(createBookingPanel(booking));
                bookingsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            // Fill remaining space to keep fixed height if less bookings
            int minBookings = 4; // assuming 4 bookings fill the area nicely
            int toAdd = minBookings - bookings.size();
            for (int i = 0; i < toAdd; i++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setOpaque(false);
                emptyPanel.setPreferredSize(new Dimension(0, 80)); // approx booking panel height + margin
                bookingsPanel.add(emptyPanel);
            }
        }

        bookingsPanel.revalidate();
        bookingsPanel.repaint();
    }

    private List<BookingDetails> fetchBookings() {
        try {
            return app.bookings().bookingsOf(username);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading bookings: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return List.of();
        }
    }

    private JPanel createBookingPanel(BookingDetails booking) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(10, 10, 10, 10)));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        // Added departure date and time here
        String basicInfo = String.format(
                "<html><b>%s → %s</b> &nbsp;&nbsp;&nbsp; Departure: %s %s &nbsp;&nbsp;&nbsp; Tickets: %d &nbsp;&nbsp;&nbsp; Total: %.2f BDT</html>",
                booking.flight().source(), booking.flight().destination(), booking.flight().departureDate().toString(), booking.flight().departureTime().toString(), booking.tickets(), booking.totalPrice());
        JLabel basicInfoLabel = new JLabel(basicInfo);
        basicInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton toggleButton = new JButton("Details ▼");
        toggleButton.setFocusPainted(false);
        toggleButton.setBackground(new Color(70, 130, 180));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        headerPanel.add(basicInfoLabel, BorderLayout.WEST);
        headerPanel.add(toggleButton, BorderLayout.EAST);

        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 10, 8));
        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        detailsPanel.add(new JLabel("Flight Name:"));
        detailsPanel.add(new JLabel(booking.flight().name()));
        detailsPanel.add(new JLabel("Flight Model:"));
        detailsPanel.add(new JLabel(booking.flight().model()));
        detailsPanel.add(new JLabel("Departure Airport:"));
        detailsPanel.add(new JLabel(booking.flight().departAirport() + " (" + booking.flight().sourceCountry() + ")"));
        detailsPanel.add(new JLabel("Arrival Airport:"));
        detailsPanel.add(new JLabel(booking.flight().arrivalAirport() + " (" + booking.flight().destinationCountry() + ")"));
        detailsPanel.add(new JLabel("Class:"));
        detailsPanel.add(new JLabel(booking.flight().travelClass()));
        detailsPanel.add(new JLabel("Flight Date:"));
        detailsPanel.add(new JLabel(booking.flight().departureDate().toString()));
        detailsPanel.add(new JLabel("Departure Time:"));
        detailsPanel.add(new JLabel(booking.flight().departureTime().toString()));
        detailsPanel.add(new JLabel("Arrival Date:"));
        detailsPanel.add(new JLabel(booking.flight().arrivalDate().toString()));
        detailsPanel.add(new JLabel("Arrival Time:"));
        detailsPanel.add(new JLabel(booking.flight().arrivalTime().toString()));
        detailsPanel.add(new JLabel("Journey Time:"));
        detailsPanel.add(new JLabel(booking.flight().journeyHours() + " (hrs)"));
        detailsPanel.add(new JLabel("Number of Stops:"));
        detailsPanel.add(new JLabel(String.valueOf(booking.flight().stops())));
        detailsPanel.add(new JLabel("Transitional Points:"));
        detailsPanel.add(new JLabel(booking.flight().transitPoint() == null || booking.flight().transitPoint().isEmpty() ? "-" : booking.flight().transitPoint()));
        detailsPanel.add(new JLabel("Baggage Policy:"));
        detailsPanel.add(new JLabel(booking.flight().baggagePolicy()));
        detailsPanel.add(new JLabel("Refundability:"));
        detailsPanel.add(new JLabel(booking.flight().refundabilityLabel()));
        detailsPanel.add(new JLabel("Price per Ticket:"));
        detailsPanel.add(new JLabel(booking.flight().price() + " BDT"));
        detailsPanel.add(new JLabel("Booking Purchased On:"));
        detailsPanel.add(new JLabel(booking.bookedAt().toString()));

        detailsPanel.setVisible(false);

        JButton cancelButton = new JButton("Cancel Booking");
        cancelButton.setBackground(new Color(220, 53, 69));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(cancelButton);

        JPanel detailsContainer = new JPanel(new BorderLayout());
        detailsContainer.setOpaque(false);
        detailsContainer.add(detailsPanel, BorderLayout.CENTER);
        detailsContainer.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(detailsContainer, BorderLayout.CENTER);

        toggleButton.addActionListener(e -> {
            boolean visible = detailsPanel.isVisible();
            detailsPanel.setVisible(!visible);
            toggleButton.setText(visible ? "Details ▼" : "Details ▲");
            SwingUtilities.getWindowAncestor(mainPanel).revalidate();
        });

        cancelButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel this booking?",
                    "Confirm Cancel", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cancelBooking(booking.bookingId());
                loadBookings();
            }
        });

        return mainPanel;
    }

    /** Cancels this booking only; the old query deleted every booking of the user on the same flight. */
    private void cancelBooking(int bookingId) {
        try {
            if (app.bookings().cancel(bookingId)) {
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
