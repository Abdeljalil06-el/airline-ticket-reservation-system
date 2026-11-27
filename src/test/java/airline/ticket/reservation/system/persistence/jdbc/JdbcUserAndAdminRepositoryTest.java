package airline.ticket.reservation.system.persistence.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import airline.ticket.reservation.system.domain.UserProfile;
import java.sql.SQLException;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcUserAndAdminRepositoryTest {

    private static final UserProfile DEMO = new UserProfile("demo", "Demo", "User", "Male",
            LocalDate.of(1999, 1, 15), "Bangladesh", "01712345678", "AB123456");

    private TestDatabase db;
    private JdbcUserRepository users;
    private JdbcAdminRepository admins;

    @BeforeEach
    void setUp() {
        db = TestDatabase.create();
        users = new JdbcUserRepository(db);
        admins = new JdbcAdminRepository(db);
    }

    @AfterEach
    void tearDown() throws SQLException {
        db.close();
    }

    @Test
    void createdUserCanBeFoundWithProfileAndPassword() {
        users.create(DEMO, "stored-hash");

        assertThat(users.exists("demo")).isTrue();
        assertThat(users.exists("nobody")).isFalse();
        assertThat(users.passportExists("AB123456")).isTrue();
        assertThat(users.findByUsername("demo")).contains(DEMO);
        assertThat(users.findPasswordHash("demo")).contains("stored-hash");
        assertThat(users.findByUsername("nobody")).isEmpty();
    }

    @Test
    void profileAndPasswordAreUpdatedSeparately() {
        users.create(DEMO, "old-hash");
        UserProfile changed = new UserProfile("demo", "Changed", "Name", "Female",
                LocalDate.of(1990, 5, 5), "Nepal", "01898765432", "XY987654");

        users.updateProfile(changed);
        assertThat(users.findByUsername("demo")).contains(changed);
        assertThat(users.findPasswordHash("demo")).contains("old-hash");

        users.updatePasswordHash("demo", "new-hash");
        assertThat(users.findPasswordHash("demo")).contains("new-hash");
    }

    @Test
    void adminPasswordIsReadAndUpdated() {
        db.execute("INSERT INTO employee_login (Emp_ID, Password) VALUES ('1001', 'admin123')");

        assertThat(admins.findPasswordHash("1001")).contains("admin123");
        assertThat(admins.findPasswordHash("9999")).isEmpty();

        admins.updatePasswordHash("1001", "hashed");
        assertThat(admins.findPasswordHash("1001")).contains("hashed");
    }
}
