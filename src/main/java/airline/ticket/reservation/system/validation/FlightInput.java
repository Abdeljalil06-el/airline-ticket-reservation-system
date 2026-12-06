package airline.ticket.reservation.system.validation;

/** The flight form exactly as typed by the admin (all text), before validation. */
public record FlightInput(
        String name,
        String source,
        String destination,
        String travelClass,
        String date,
        String departureTime,
        String arrivalTime,
        String arrivalDate,
        String stops,
        String transitPoint,
        String baggagePolicy,
        String refundable,
        String price,
        String journeyHours,
        String sourceCountry,
        String destinationCountry,
        String journeyTimeText,
        String model,
        String departAirport,
        String departTerminal,
        String arrivalAirport,
        String arrivalTerminal) {
}
