package airline.ticket.reservation.system.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashDoesNotContainThePassword() {
        String hash = hasher.hash("demo123");

        assertThat(hash).startsWith("pbkdf2$").doesNotContain("demo123");
    }

    @Test
    void samePasswordGivesDifferentHashesBecauseOfTheSalt() {
        assertThat(hasher.hash("demo123")).isNotEqualTo(hasher.hash("demo123"));
    }

    @Test
    void matchesOnlyTheRightPassword() {
        String hash = hasher.hash("demo123");

        assertThat(hasher.matches("demo123", hash)).isTrue();
        assertThat(hasher.matches("demo124", hash)).isFalse();
        assertThat(hasher.matches("", hash)).isFalse();
    }

    @Test
    void legacyPlainTextPasswordsStillWorkAndAreFlaggedForUpgrade() {
        // Existing databases store passwords in plain text; they are re-hashed at the next login.
        assertThat(hasher.matches("demo123", "demo123")).isTrue();
        assertThat(hasher.matches("wrong", "demo123")).isFalse();
        assertThat(hasher.needsRehash("demo123")).isTrue();
        assertThat(hasher.needsRehash(hasher.hash("demo123"))).isFalse();
    }

    @Test
    void malformedHashNeverMatches() {
        assertThat(hasher.matches("demo123", "pbkdf2$not-a-number$abc$def")).isFalse();
        assertThat(hasher.matches("demo123", "pbkdf2$1000$only-three-parts")).isFalse();
        assertThat(hasher.matches("demo123", null)).isFalse();
    }
}
