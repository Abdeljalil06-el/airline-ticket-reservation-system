package airline.ticket.reservation.system.validation;

import java.util.List;

/** Either a valid value, or the list of problems found (value is null then). */
public record ValidationResult<T>(T value, List<String> errors) {

    public ValidationResult {
        errors = List.copyOf(errors);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }
}
