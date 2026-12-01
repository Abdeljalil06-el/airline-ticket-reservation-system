package airline.ticket.reservation.system.pricing;

/** Recommendation shown under each flight in the search results. */
public enum PriceAdvice {

    BUY_NOW("Buy now – price may increase as departure nears.", "Best price is available today."),
    WAIT("Wait – model predicts better prices soon.", "Better prices expected if you wait."),
    AVERAGE("Price is average – monitor regularly.", "Could go up or down. Consider buying soon."),
    DEPARTED("Departure date is today or past.", "This flight can no longer be advised on."),
    UNAVAILABLE("Prediction error", "The price prediction service is not reachable.");

    private final String message;
    private final String tooltip;

    PriceAdvice(String message, String tooltip) {
        this.message = message;
        this.tooltip = tooltip;
    }

    public String message() {
        return message;
    }

    public String tooltip() {
        return tooltip;
    }
}
