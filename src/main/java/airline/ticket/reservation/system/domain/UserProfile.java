package airline.ticket.reservation.system.domain;

import java.time.LocalDate;

/** Personal details of a customer account (user_details without the password). */
public record UserProfile(
        String username,
        String firstName,
        String lastName,
        String gender,
        LocalDate dateOfBirth,
        String country,
        String contactNo,
        String passportNo) {
}
