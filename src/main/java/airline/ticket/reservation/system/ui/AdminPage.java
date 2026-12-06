package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.AppContext;
import airline.ticket.reservation.system.domain.BookingDetails;
import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.persistence.DataAccessException;
import airline.ticket.reservation.system.pricing.PriceCalculator;
import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;

/** Admin dashboard. All data access now goes through the services in {@link AppContext}. */
public class AdminPage extends JFrame {
    private final AppContext app;
    private CardLayout cardLayout;
    private JPanel contentPanel, sidebar;
    private JTable flightsTable, bookingsTable;
    private DefaultTableModel flightsModel, bookingsModel;

    public AdminPage(AppContext app) {
        this.app = app;
        try { UIManager.setLookAndFeel(new FlatIntelliJLaf()); } catch (Exception ignored) {}
        setTitle("Admin Dashboard");
        setSize(1200, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        sidebar = new JPanel(new GridLayout(0, 1, 10, 10));
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        sidebar.setBackground(new Color(25, 25, 60));
        sidebar.setBorder(new EmptyBorder(30, 10, 30, 10));

        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);

        String[] menuItems = {"Manage Flights", "Bookings", "Book Ticket", "Logout"};
for (String item : menuItems) {
    JButton btn = createSidebarButton(item);
    sidebar.add(btn);
    switch (item) {
        case "Manage Flights" -> contentPanel.add(createFlightsPanel(), item);
        case "Bookings" -> contentPanel.add(createBookingsPanel(), item);
        case "Book Ticket" -> contentPanel.add(createBookTicketPanel(), item);
        // Do NOT add panel for Logout
    }
    btn.addActionListener(e -> {
        if(item.equals("Logout")) {
            logout();           // call logout directly on Logout button click
        } else {
            cardLayout.show(contentPanel, item);
            highlightActiveButton(btn);
        }
    });
}


        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        setVisible(true);

        loadFlightData();
        loadBookingData();
    }

    private void highlightActiveButton(JButton active) {
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JButton btn) btn.setBackground(new Color(50, 50, 120));
        }
        active.setBackground(new Color(100, 100, 180));
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(50, 50, 120));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { button.setBackground(new Color(70, 70, 150)); }
            public void mouseExited(MouseEvent evt) {
                if (!button.getBackground().equals(new Color(100, 100, 180))) {
                    button.setBackground(new Color(50, 50, 120));
                }
            }
        });
        return button;
    }

    private JPanel createFlightsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        flightsModel = new DefaultTableModel();
        flightsModel.setColumnIdentifiers(new String[]{"Flight ID", "Airline", "From", "To", "Departure", "Price"});
        flightsTable = new JTable(flightsModel);
        JScrollPane scrollPane = new JScrollPane(flightsTable);

        JPanel btnPanel = new JPanel();
        btnPanel.add(createFlatButton("Add", this::addFlight));
        btnPanel.add(createFlatButton("Edit", this::editFlight));
        btnPanel.add(createFlatButton("Delete", this::deleteFlight));
        btnPanel.add(createFlatButton("Details", this::showFlightDetails));

        panel.add(new JLabel("Flights List", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        bookingsModel = new DefaultTableModel();
        bookingsModel.setColumnIdentifiers(new String[]{"Booking ID", "Username", "Flight ID", "From", "To", "Departure", "Tickets", "Total Price", "Booked At"});
        bookingsTable = new JTable(bookingsModel);
        JScrollPane scrollPane = new JScrollPane(bookingsTable);

        JPanel btnPanel = new JPanel();
        btnPanel.add(createFlatButton("Cancel", this::deleteBooking));

        panel.add(new JLabel("All Bookings", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createBookTicketPanel() {
        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(new EmptyBorder(30, 150, 30, 150));

        JTextField userField = new JTextField();
        JTextField flightIdField = new JTextField();
        JTextField fromField = new JTextField(); fromField.setEditable(false);
        JTextField toField = new JTextField(); toField.setEditable(false);
        JTextField timeField = new JTextField(); timeField.setEditable(false);
        JTextField classField = new JTextField(); classField.setEditable(false);
        JTextField priceField = new JTextField(); priceField.setEditable(false);
        JComboBox<Integer> ticketCount = new JComboBox<>();
        JLabel totalPriceLabel = new JLabel();

        // same limit as customer bookings (it used to be 8 here and 4 there)
        for (int i = 1; i <= PriceCalculator.MAX_TICKETS; i++) ticketCount.addItem(i);

        flightIdField.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                findFlight(flightIdField.getText()).ifPresent(flight -> {
                    fromField.setText(flight.source());
                    toField.setText(flight.destination());
                    timeField.setText(flight.departureTime().toString());
                    classField.setText(flight.travelClass());
                    priceField.setText(String.valueOf(flight.price()));
                    totalPriceLabel.setText("");
                });
            }
        });

        ticketCount.addActionListener(e -> findFlight(flightIdField.getText()).ifPresent(flight ->
                totalPriceLabel.setText("Total: " + app.bookings().quote(flight, (int) ticketCount.getSelectedItem()).total())));

        JButton bookBtn = createFlatButton("Book Now", () -> {
            try {
                int flightId = Integer.parseInt(flightIdField.getText().trim());
                app.bookings().bookOnBehalfOf(userField.getText().trim(), flightId, (int) ticketCount.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Booking successful");
                loadBookingData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a numeric flight ID");
            } catch (IllegalArgumentException | DataAccessException ex) {
                JOptionPane.showMessageDialog(this, "Booking failed: " + ex.getMessage());
            }
        });

        panel.add(new JLabel("Username:")); panel.add(userField);
        panel.add(new JLabel("Flight ID:")); panel.add(flightIdField);
        panel.add(new JLabel("From:")); panel.add(fromField);
        panel.add(new JLabel("To:")); panel.add(toField);
        panel.add(new JLabel("Departure Time:")); panel.add(timeField);
        panel.add(new JLabel("Class:")); panel.add(classField);
        panel.add(new JLabel("Price:")); panel.add(priceField);
        panel.add(new JLabel("Tickets:")); panel.add(ticketCount);
        panel.add(totalPriceLabel); panel.add(bookBtn);
        return panel;
    }

    private Optional<Flight> findFlight(String idText) {
        try {
            return app.flights().findById(Integer.parseInt(idText.trim()));
        } catch (NumberFormatException | DataAccessException e) {
            return Optional.empty();
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginOption(app).setVisible(true);
        }
    }

    private JButton createFlatButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setBackground(new Color(60, 130, 200));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void loadFlightData() {
        flightsModel.setRowCount(0);
        try {
            for (Flight f : app.flights().findAll()) {
                flightsModel.addRow(new Object[]{f.id(), f.name(), f.source(), f.destination(),
                        f.departureDate() + " " + f.departureTime(), f.price()});
            }
        } catch (DataAccessException e) {
            showDatabaseError();
        }
    }

    private void loadBookingData() {
        bookingsModel.setRowCount(0);
        try {
            for (BookingDetails b : app.bookings().allBookings()) {
                Flight f = b.flight();
                bookingsModel.addRow(new Object[]{b.bookingId(), b.username(), f.id(), f.source(), f.destination(),
                        f.departureDate() + " " + f.departureTime(), b.tickets(), b.totalPrice(), b.bookedAt()});
            }
        } catch (DataAccessException e) {
            showDatabaseError();
        }
    }

    /** Cancels the selected booking only (the old query deleted every booking of that user on that flight). */
    private void deleteBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row == -1) return;
        int bookingId = (int) bookingsModel.getValueAt(row, 0);
        try {
            app.bookings().cancel(bookingId);
            loadBookingData();
        } catch (DataAccessException e) {
            showDatabaseError();
        }
    }

    private void addFlight() {
        new FlightFormDialog(this, app.flights(), "Add Flight", null, this::loadFlightData);
    }

    private void editFlight() {
        int row = flightsTable.getSelectedRow();
        if (row == -1) return;
        int flightId = (int) flightsModel.getValueAt(row, 0);
        new FlightFormDialog(this, app.flights(), "Edit Flight", flightId, this::loadFlightData);
    }

    private void deleteFlight() {
        int row = flightsTable.getSelectedRow();
        if (row == -1) return;
        int flightId = (int) flightsModel.getValueAt(row, 0);
        try {
            app.flights().delete(flightId);
            loadFlightData();
            loadBookingData();
        } catch (DataAccessException e) {
            showDatabaseError();
        }
    }

    private void showFlightDetails() {
        int row = flightsTable.getSelectedRow();
        if (row == -1) return;
        int flightId = (int) flightsModel.getValueAt(row, 0);
        new FlightFormDialog(this, app.flights(), "Flight Details", flightId, null, true);
    }

    private void showDatabaseError() {
        JOptionPane.showMessageDialog(this, "Could not reach the database.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}
