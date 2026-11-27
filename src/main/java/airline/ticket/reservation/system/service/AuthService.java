package airline.ticket.reservation.system.service;

import airline.ticket.reservation.system.domain.UserProfile;
import airline.ticket.reservation.system.domain.UserSession;
import airline.ticket.reservation.system.persistence.AdminRepository;
import airline.ticket.reservation.system.persistence.UserRepository;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Login, registration and password management. This logic used to be spread over LoginPage,
 * CreateAccount, MyDetails and AdminLoginDialog, each with its own SQL and plain-text passwords.
 */
public final class AuthService {

    private final UserRepository users;
    private final AdminRepository admins;
    private final PasswordHasher hasher;
    private final UserSession session;

    public AuthService(UserRepository users, AdminRepository admins, PasswordHasher hasher, UserSession session) {
        this.users = users;
        this.admins = admins;
        this.hasher = hasher;
        this.session = session;
    }

    /** Checks the customer's password and, if it matches, starts the session. */
    public boolean login(String username, String password) {
        boolean ok = verify(password, users.findPasswordHash(username),
                hash -> users.updatePasswordHash(username, hash));
        if (ok) {
            session.login(username);
        }
        return ok;
    }

    public boolean adminLogin(String employeeId, String password) {
        return verify(password, admins.findPasswordHash(employeeId),
                hash -> admins.updatePasswordHash(employeeId, hash));
    }

    public void logout() {
        session.logout();
    }

    public void register(UserProfile profile, String password) {
        users.create(profile, hasher.hash(password));
    }

    public boolean checkPassword(String username, String password) {
        return users.findPasswordHash(username).map(stored -> hasher.matches(password, stored)).orElse(false);
    }

    public void changePassword(String username, String newPassword) {
        users.updatePasswordHash(username, hasher.hash(newPassword));
    }

    /** Resets a forgotten password, but only if the passport number matches the account. */
    public boolean resetPassword(String username, String passportNo, String newPassword) {
        boolean identityConfirmed = users.findByUsername(username)
                .map(profile -> profile.passportNo().equalsIgnoreCase(passportNo.trim()))
                .orElse(false);
        if (identityConfirmed) {
            changePassword(username, newPassword);
        }
        return identityConfirmed;
    }

    private boolean verify(String password, Optional<String> stored, Consumer<String> saveUpgradedHash) {
        if (stored.isEmpty() || !hasher.matches(password, stored.get())) {
            return false;
        }
        if (hasher.needsRehash(stored.get())) {
            saveUpgradedHash.accept(hasher.hash(password));
        }
        return true;
    }
}
