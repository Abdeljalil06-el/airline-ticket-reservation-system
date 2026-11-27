package airline.ticket.reservation.system.domain;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A scheduled flight (one row of flight_details).
 *
 * <p>Before the refactoring there was no Flight type: rows travelled through the code as
 * {@code ResultSet} column numbers and {@code JLabel} text. The class has 23 fields, so it is
 * created with a {@link Builder} instead of a constructor with 23 parameters.
 */
public final class Flight {

    private final int id;
    private final String name;
    private final String source;
    private final String destination;
    private final String travelClass;
    private final LocalDate departureDate;
    private final LocalTime departureTime;
    private final LocalDate arrivalDate;
    private final LocalTime arrivalTime;
    private final int stops;
    private final String transitPoint;
    private final String baggagePolicy;
    private final boolean refundable;
    private final int price;
    private final double journeyHours;
    private final String sourceCountry;
    private final String destinationCountry;
    private final String journeyTimeText;
    private final String model;
    private final String departAirport;
    private final int departTerminal;
    private final String arrivalAirport;
    private final int arrivalTerminal;

    private Flight(Builder b) {
        this.id = b.id;
        this.name = b.name;
        this.source = b.source;
        this.destination = b.destination;
        this.travelClass = b.travelClass;
        this.departureDate = b.departureDate;
        this.departureTime = b.departureTime;
        this.arrivalDate = b.arrivalDate;
        this.arrivalTime = b.arrivalTime;
        this.stops = b.stops;
        this.transitPoint = b.transitPoint;
        this.baggagePolicy = b.baggagePolicy;
        this.refundable = b.refundable;
        this.price = b.price;
        this.journeyHours = b.journeyHours;
        this.sourceCountry = b.sourceCountry;
        this.destinationCountry = b.destinationCountry;
        this.journeyTimeText = b.journeyTimeText;
        this.model = b.model;
        this.departAirport = b.departAirport;
        this.departTerminal = b.departTerminal;
        this.arrivalAirport = b.arrivalAirport;
        this.arrivalTerminal = b.arrivalTerminal;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int id() { return id; }
    public String name() { return name; }
    public String source() { return source; }
    public String destination() { return destination; }
    public String travelClass() { return travelClass; }
    public LocalDate departureDate() { return departureDate; }
    public LocalTime departureTime() { return departureTime; }
    public LocalDate arrivalDate() { return arrivalDate; }
    public LocalTime arrivalTime() { return arrivalTime; }
    public int stops() { return stops; }
    public String transitPoint() { return transitPoint; }
    public String baggagePolicy() { return baggagePolicy; }
    public boolean refundable() { return refundable; }
    public int price() { return price; }
    public double journeyHours() { return journeyHours; }
    public String sourceCountry() { return sourceCountry; }
    public String destinationCountry() { return destinationCountry; }
    public String journeyTimeText() { return journeyTimeText; }
    public String model() { return model; }
    public String departAirport() { return departAirport; }
    public int departTerminal() { return departTerminal; }
    public String arrivalAirport() { return arrivalAirport; }
    public int arrivalTerminal() { return arrivalTerminal; }

    /** "Yes" / "No", the values stored in the database and shown on screen. */
    public String refundabilityLabel() {
        return refundable ? "Yes" : "No";
    }

    @Override
    public String toString() {
        return "Flight{" + id + ", " + name + ", " + source + " -> " + destination + ", "
                + departureDate + " " + departureTime + ", " + price + " BDT}";
    }

    /** Builder for {@link Flight}; unset text fields default to an empty string. */
    public static final class Builder {
        private int id;
        private String name = "";
        private String source = "";
        private String destination = "";
        private String travelClass = "";
        private LocalDate departureDate;
        private LocalTime departureTime;
        private LocalDate arrivalDate;
        private LocalTime arrivalTime;
        private int stops;
        private String transitPoint = "";
        private String baggagePolicy = "";
        private boolean refundable;
        private int price;
        private double journeyHours;
        private String sourceCountry = "";
        private String destinationCountry = "";
        private String journeyTimeText = "";
        private String model = "";
        private String departAirport = "";
        private int departTerminal;
        private String arrivalAirport = "";
        private int arrivalTerminal;

        private Builder() {
        }

        public Builder id(int id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder destination(String destination) { this.destination = destination; return this; }
        public Builder travelClass(String travelClass) { this.travelClass = travelClass; return this; }
        public Builder departureDate(LocalDate date) { this.departureDate = date; return this; }
        public Builder departureTime(LocalTime time) { this.departureTime = time; return this; }
        public Builder arrivalDate(LocalDate date) { this.arrivalDate = date; return this; }
        public Builder arrivalTime(LocalTime time) { this.arrivalTime = time; return this; }
        public Builder stops(int stops) { this.stops = stops; return this; }
        public Builder transitPoint(String transitPoint) { this.transitPoint = transitPoint; return this; }
        public Builder baggagePolicy(String baggagePolicy) { this.baggagePolicy = baggagePolicy; return this; }
        public Builder refundable(boolean refundable) { this.refundable = refundable; return this; }
        public Builder price(int price) { this.price = price; return this; }
        public Builder journeyHours(double journeyHours) { this.journeyHours = journeyHours; return this; }
        public Builder sourceCountry(String country) { this.sourceCountry = country; return this; }
        public Builder destinationCountry(String country) { this.destinationCountry = country; return this; }
        public Builder journeyTimeText(String text) { this.journeyTimeText = text; return this; }
        public Builder model(String model) { this.model = model; return this; }
        public Builder departAirport(String airport) { this.departAirport = airport; return this; }
        public Builder departTerminal(int terminal) { this.departTerminal = terminal; return this; }
        public Builder arrivalAirport(String airport) { this.arrivalAirport = airport; return this; }
        public Builder arrivalTerminal(int terminal) { this.arrivalTerminal = terminal; return this; }

        public Flight build() {
            return new Flight(this);
        }
    }
}
