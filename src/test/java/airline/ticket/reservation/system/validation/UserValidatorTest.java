package airline.ticket.reservation.system.validation;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.UserProfile;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class UserValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2030, 6, 15);
    private final UserValidator validator =
            new UserValidator(Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    private static UserProfile profile(String phone, LocalDate dob, String passport) {
        return new UserProfile("demo", "Demo", "User", "Male", dob, "Bangladesh", phone, passport);
    }

    private static final UserProfile VALID = profile("01712345678", LocalDate.of(1999, 1, 15), "AB123456");

    @Test
    void validProfileHasNoErrors() {
        assertThat(validator.validateProfile(VALID)).isEmpty();
    }

    @Test
    void phoneRuleIsTheSameForRegistrationAndProfile() {
        // Bug B6: registration wanted 11 digits, the profile screen 10 digits.
        assertThat(validator.validateProfile(profile("01712345678", VALID.dateOfBirth(), "AB123456"))).isEmpty();
        assertThat(validator.validateProfile(profile("0171234567", VALID.dateOfBirth(), "AB123456")))
                .anyMatch(e -> e.contains("Contact number"));
        assertThat(validator.validateProfile(profile("02712345678", VALID.dateOfBirth(), "AB123456")))
                .anyMatch(e -> e.contains("Contact number"));
    }

    @Test
    void userMustBeAtLeastEighteen() {
        assertThat(validator.validateProfile(profile("01712345678", TODAY.minusYears(18), "AB123456"))).isEmpty();
        assertThat(validator.validateProfile(profile("01712345678", TODAY.minusYears(18).plusDays(1), "AB123456")))
                .anyMatch(e -> e.contains("18"));
        assertThat(validator.validateProfile(profile("01712345678", null, "AB123456")))
                .anyMatch(e -> e.contains("Date of birth"));
    }

    @Test
    void passportMustBeSixToNineLettersOrDigits() {
        assertThat(validator.validateProfile(profile("01712345678", VALID.dateOfBirth(), "AB12345"))).isEmpty();
        assertThat(validator.validateProfile(profile("01712345678", VALID.dateOfBirth(), "AB12")))
                .anyMatch(e -> e.contains("Passport"));
        assertThat(validator.validateProfile(profile("01712345678", VALID.dateOfBirth(), "AB-12345")))
                .anyMatch(e -> e.contains("Passport"));
    }

    @Test
    void namesAllowSpacesButNotDigits() {
        UserProfile spaced = new UserProfile("demo", "Abdel Jalil", "El-Achehab", "Male", VALID.dateOfBirth(),
                "Morocco", "01712345678", "AB123456");
        UserProfile digits = new UserProfile("demo", "Demo1", "User", "Male", VALID.dateOfBirth(),
                "Bangladesh", "01712345678", "AB123456");

        assertThat(validator.validateProfile(spaced)).isEmpty();
        assertThat(validator.validateProfile(digits)).anyMatch(e -> e.contains("First name"));
    }

    @Test
    void requiredFieldsAreReportedTogether() {
        UserProfile empty = new UserProfile("", "", "", "", null, "", "", "");

        assertThat(validator.validateProfile(empty)).hasSizeGreaterThanOrEqualTo(7);
    }

    @Test
    void newPasswordNeedsSixCharactersAndMatchingConfirmation() {
        assertThat(validator.validateNewPassword("secret", "secret")).isEmpty();
        assertThat(validator.validateNewPassword("short", "short")).anyMatch(e -> e.contains("6"));
        assertThat(validator.validateNewPassword("secret", "secreT")).anyMatch(e -> e.contains("match"));
    }
}
