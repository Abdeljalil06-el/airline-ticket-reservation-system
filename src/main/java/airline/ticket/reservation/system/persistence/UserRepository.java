package airline.ticket.reservation.system.persistence;

import airline.ticket.reservation.system.domain.UserProfile;
import java.util.Optional;

/**
 * Access to the user_details table (Repository pattern).
 * Password checking is not done here: the repository only stores and returns the stored value,
 * and {@code AuthService} decides whether a password matches.
 */
public interface UserRepository {

    boolean exists(String username);

    boolean passportExists(String passportNo);

    Optional<UserProfile> findByUsername(String username);

    void create(UserProfile profile, String passwordHash);

    void updateProfile(UserProfile profile);

    Optional<String> findPasswordHash(String username);

    void updatePasswordHash(String username, String passwordHash);
}
