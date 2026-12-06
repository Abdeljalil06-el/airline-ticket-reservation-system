package airline.ticket.reservation.system.validation;

import airline.ticket.reservation.system.domain.UserProfile;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Customer data rules, shared by the registration and "My Details" screens. Before the refactoring
 * each screen had its own rules and they disagreed (phone 11 vs 10 digits, minimum age 15 vs 18).
 */
public final class UserValidator {

    public static final int MIN_AGE = 18;
    public static final int MIN_PASSWORD_LENGTH = 6;

    /** Bangladeshi mobile number: 01, an operator digit 3-9, then 8 digits (11 digits in total). */
    private static final Pattern PHONE = Pattern.compile("01[3-9]\\d{8}");
    private static final Pattern PASSPORT = Pattern.compile("[A-Za-z0-9]{6,9}");
    private static final Pattern NAME = Pattern.compile("[A-Za-z]+([ '-][A-Za-z]+)*");
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.]{3,30}");

    private final Clock clock;

    public UserValidator(Clock clock) {
        this.clock = clock;
    }

    public List<String> validateProfile(UserProfile p) {
        List<String> errors = new ArrayList<>();
        check(errors, matches(USERNAME, p.username()), "Username must be 3-30 letters, digits, '_' or '.'");
        check(errors, matches(NAME, p.firstName()), "First name must contain letters only");
        check(errors, matches(NAME, p.lastName()), "Last name must contain letters only");
        check(errors, !blank(p.gender()), "Gender is required");
        if (p.dateOfBirth() == null) {
            errors.add("Date of birth is required");
        } else {
            check(errors, !p.dateOfBirth().isAfter(LocalDate.now(clock).minusYears(MIN_AGE)),
                    "You must be at least " + MIN_AGE + " years old");
        }
        check(errors, !blank(p.country()), "Country is required");
        check(errors, matches(PHONE, p.contactNo()), "Contact number must be an 11-digit mobile number (01XXXXXXXXX)");
        check(errors, matches(PASSPORT, p.passportNo()), "Passport number must be 6-9 letters or digits");
        return errors;
    }

    public List<String> validateNewPassword(String password, String confirmation) {
        List<String> errors = new ArrayList<>();
        check(errors, password != null && password.length() >= MIN_PASSWORD_LENGTH,
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        check(errors, password != null && password.equals(confirmation), "Passwords do not match");
        return errors;
    }

    private static boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value.trim()).matches();
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static void check(List<String> errors, boolean ok, String message) {
        if (!ok) {
            errors.add(message);
        }
    }
}
