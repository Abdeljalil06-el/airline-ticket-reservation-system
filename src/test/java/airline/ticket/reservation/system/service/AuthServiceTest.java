package airline.ticket.reservation.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import airline.ticket.reservation.system.domain.UserProfile;
import airline.ticket.reservation.system.domain.UserSession;
import airline.ticket.reservation.system.persistence.AdminRepository;
import airline.ticket.reservation.system.persistence.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final UserProfile DEMO = new UserProfile("demo", "Demo", "User", "Male",
            LocalDate.of(1999, 1, 15), "Bangladesh", "01712345678", "AB123456");

    @Mock
    private UserRepository users;
    @Mock
    private AdminRepository admins;

    private final PasswordHasher hasher = new PasswordHasher();
    private final UserSession session = new UserSession();
    private AuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AuthService(users, admins, hasher, session);
    }

    @Test
    void successfulLoginStartsTheSession() {
        when(users.findPasswordHash("demo")).thenReturn(Optional.of(hasher.hash("demo123")));

        assertThat(auth.login("demo", "demo123")).isTrue();
        assertThat(session.username()).contains("demo");
    }

    @Test
    void wrongPasswordOrUnknownUserIsRejected() {
        when(users.findPasswordHash("demo")).thenReturn(Optional.of(hasher.hash("demo123")));
        when(users.findPasswordHash("ghost")).thenReturn(Optional.empty());

        assertThat(auth.login("demo", "nope")).isFalse();
        assertThat(auth.login("ghost", "demo123")).isFalse();
        assertThat(session.username()).isEmpty();
    }

    @Test
    void plainTextPasswordIsReplacedByAHashAtLogin() {
        when(users.findPasswordHash("demo")).thenReturn(Optional.of("demo123"));

        assertThat(auth.login("demo", "demo123")).isTrue();

        verify(users).updatePasswordHash(eq("demo"), argThat(hash -> hasher.matches("demo123", hash)
                && !hash.equals("demo123")));
    }

    @Test
    void registrationStoresAHashNotThePassword() {
        auth.register(DEMO, "demo123");

        verify(users).create(eq(DEMO), argThat(hash -> !hash.equals("demo123") && hasher.matches("demo123", hash)));
    }

    @Test
    void passwordResetRequiresTheMatchingPassportNumber() {
        // Bug B8: the old reset only asked for a username, so anyone could take over an account.
        when(users.findByUsername("demo")).thenReturn(Optional.of(DEMO));

        assertThat(auth.resetPassword("demo", "WRONG000", "newpass1")).isFalse();
        verify(users, never()).updatePasswordHash(anyString(), anyString());

        assertThat(auth.resetPassword("demo", "ab123456", "newpass1")).isTrue();
        verify(users).updatePasswordHash(eq("demo"), argThat(hash -> hasher.matches("newpass1", hash)));
    }

    @Test
    void adminLoginChecksTheEmployeeTable() {
        when(admins.findPasswordHash("1001")).thenReturn(Optional.of(hasher.hash("admin123")));

        assertThat(auth.adminLogin("1001", "admin123")).isTrue();
        assertThat(auth.adminLogin("1001", "wrong")).isFalse();
    }

    @Test
    void logoutEndsTheSession() {
        session.login("demo");

        auth.logout();

        assertThat(session.username()).isEmpty();
    }
}
