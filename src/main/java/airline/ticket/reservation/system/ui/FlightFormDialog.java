package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.domain.Flight;
import airline.ticket.reservation.system.persistence.DataAccessException;
import airline.ticket.reservation.system.persistence.FlightRepository;
import airline.ticket.reservation.system.validation.FlightInput;
import airline.ticket.reservation.system.validation.FlightValidator;
import airline.ticket.reservation.system.validation.ValidationResult;
import javax.swing.*;
import java.awt.*;
import java.time.Clock;

/** Add / edit / view a flight. Validation lives in {@link FlightValidator}, storage in {@link FlightRepository}. */
public class FlightFormDialog extends JDialog {
    private final JTextField flightNameField = new JTextField();
    private final JTextField sourceField = new JTextField();
    private final JTextField destinationField = new JTextField();
    private final JTextField classField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField departureTimeField = new JTextField();
    private final JTextField arrivalTimeField = new JTextField();
    private final JTextField arrivalDateField = new JTextField();
    private final JTextField stopsField = new JTextField();
    private final JTextField transitionalPointField = new JTextField();
    private final JTextField baggageField = new JTextField();
    private final JTextField refundField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField journeyHrField = new JTextField();
    private final JTextField sourceCountryField = new JTextField();
    private final JTextField destinationCountryField = new JTextField();
    private final JTextField journeyTextField = new JTextField();
    private final JTextField flightModelField = new JTextField();
    private final JTextField departAirportField = new JTextField();
    private final JTextField departTerminalField = new JTextField();
    private final JTextField arrivalAirportField = new JTextField();
    private final JTextField arrivalTerminalField = new JTextField();

    private final JButton saveButton = new JButton("Save");
    private final Integer flightId;
    private final FlightRepository flights;
    private final FlightValidator validator = new FlightValidator(Clock.systemDefaultZone());

    public FlightFormDialog(JFrame parent, FlightRepository flights, String title, Integer flightId, Runnable onSave) {
        this(parent, flights, title, flightId, onSave, false);
    }

    public FlightFormDialog(JFrame parent, FlightRepository flights, String title, Integer flightId, Runnable onSave,
                            boolean viewOnly) {
        super(parent, title, true);
        this.flightId = flightId;
        this.flights = flights;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(23, 2, 10, 5));
        addField(formPanel, "Flight Name", flightNameField, viewOnly);
        addField(formPanel, "Source", sourceField, viewOnly);
        addField(formPanel, "Destination", destinationField, viewOnly);
        addField(formPanel, "Class (e.g. Economy Class)", classField, viewOnly);
        addField(formPanel, "Date (YYYY-MM-DD)", dateField, viewOnly);
        addField(formPanel, "Departure Time (HH:MM)", departureTimeField, viewOnly);
        addField(formPanel, "Arrival Time (HH:MM)", arrivalTimeField, viewOnly);
        addField(formPanel, "Arrival Date (YYYY-MM-DD)", arrivalDateField, viewOnly);
        addField(formPanel, "No of Stops", stopsField, viewOnly);
        addField(formPanel, "Transitional Point", transitionalPointField, viewOnly);
        addField(formPanel, "Baggage Policy", baggageField, viewOnly);
        addField(formPanel, "Refundable (Yes/No)", refundField, viewOnly);
        addField(formPanel, "Price", priceField, viewOnly);
        addField(formPanel, "Journey Time (hrs)", journeyHrField, viewOnly);
        addField(formPanel, "Source Country", sourceCountryField, viewOnly);
        addField(formPanel, "Destination Country", destinationCountryField, viewOnly);
        addField(formPanel, "Journey Time (text)", journeyTextField, viewOnly);
        addField(formPanel, "Flight Model", flightModelField, viewOnly);
        addField(formPanel, "Depart Airport Name", departAirportField, viewOnly);
        addField(formPanel, "Depart Terminal", departTerminalField, viewOnly);
        addField(formPanel, "Arrival Airport Name", arrivalAirportField, viewOnly);
        addField(formPanel, "Arrival Terminal", arrivalTerminalField, viewOnly);

        add(new JScrollPane(formPanel), BorderLayout.CENTER);

        if (flightId != null) loadFlightDetails(flightId);

        JPanel buttonPanel = new JPanel();
        if (!viewOnly) {
            saveButton.addActionListener(e -> saveFlight(onSave));
            buttonPanel.add(saveButton);
        } else {
            JButton close = new JButton("Close");
            close.addActionListener(e -> dispose());
            buttonPanel.add(close);
        }

        add(buttonPanel, BorderLayout.SOUTH);
        setSize(600, 600);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field, boolean viewOnly) {
        panel.add(new JLabel(label + ":"));
        field.setEditable(!viewOnly);
        panel.add(field);
    }
    
    private FlightInput readForm() {
        return new FlightInput(flightNameField.getText(), sourceField.getText(), destinationField.getText(),
                classField.getText(), dateField.getText(), departureTimeField.getText(), arrivalTimeField.getText(),
                arrivalDateField.getText(), stopsField.getText(), transitionalPointField.getText(),
                baggageField.getText(), refundField.getText(), priceField.getText(), journeyHrField.getText(),
                sourceCountryField.getText(), destinationCountryField.getText(), journeyTextField.getText(),
                flightModelField.getText(), departAirportField.getText(), departTerminalField.getText(),
                arrivalAirportField.getText(), arrivalTerminalField.getText());
    }

    private void loadFlightDetails(int id) {
        try {
            flights.findById(id).ifPresentOrElse(this::fillForm,
                    () -> JOptionPane.showMessageDialog(this, "No flight found with ID: " + id));
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load flight details: " + ex.getMessage());
        }
    }

    private void fillForm(Flight f) {
        flightNameField.setText(f.name());
        sourceField.setText(f.source());
        destinationField.setText(f.destination());
        classField.setText(f.travelClass());
        dateField.setText(f.departureDate().toString());
        departureTimeField.setText(f.departureTime().toString());
        arrivalTimeField.setText(f.arrivalTime().toString());
        arrivalDateField.setText(f.arrivalDate().toString());
        stopsField.setText(String.valueOf(f.stops()));
        transitionalPointField.setText(f.transitPoint());
        baggageField.setText(f.baggagePolicy());
        refundField.setText(f.refundabilityLabel());
        priceField.setText(String.valueOf(f.price()));
        journeyHrField.setText(String.valueOf(f.journeyHours()));
        sourceCountryField.setText(f.sourceCountry());
        destinationCountryField.setText(f.destinationCountry());
        journeyTextField.setText(f.journeyTimeText());
        flightModelField.setText(f.model());
        departAirportField.setText(f.departAirport());
        departTerminalField.setText(String.valueOf(f.departTerminal()));
        arrivalAirportField.setText(f.arrivalAirport());
        arrivalTerminalField.setText(String.valueOf(f.arrivalTerminal()));
    }

    private void saveFlight(Runnable onSave) {
        ValidationResult<Flight> result = validator.validate(readForm(), flightId);
        if (!result.isValid()) {
            JOptionPane.showMessageDialog(this, "Please fix the following issues:\n\n- "
                    + String.join("\n- ", result.errors()), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            if (flightId == null) {
                flights.insert(result.value());
            } else {
                flights.update(result.value());
            }
            JOptionPane.showMessageDialog(this, "Flight saved successfully.");
            dispose();
            if (onSave != null) onSave.run();
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save flight: " + ex.getMessage());
        }
    }
}
