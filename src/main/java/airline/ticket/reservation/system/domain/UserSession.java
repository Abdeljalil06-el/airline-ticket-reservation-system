package airline.ticket.reservation.system.domain;

import java.util.Optional;

/**
 * The logged-in customer. Replaces the static SessionManager global: one instance is created
 * at start-up and handed to the screens that need it.
 */
public final class UserSession {

    private String username;

    public void login(String username) {
        this.username = username;
    }

    public void logout() {
        this.username = null;
    }

    public Optional<String> username() {
        return Optional.ofNullable(username);
    }

    /** The current username; only call this on screens that are reached after login. */
    public String requireUsername() {
        return username().orElseThrow(() -> new IllegalStateException("No user is logged in"));
    }
}
