package airline.ticket.reservation.system.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RememberMeStoreTest {

    @TempDir
    Path dir;

    @Test
    void remembersOnlyTheUsername() throws IOException {
        Path file = dir.resolve("login.properties");
        RememberMeStore store = new RememberMeStore(file);

        store.remember("demo");

        assertThat(store.rememberedUsername()).contains("demo");
        assertThat(Files.readString(file)).doesNotContainIgnoringCase("password");
    }

    @Test
    void forgetRemovesTheFile() {
        RememberMeStore store = new RememberMeStore(dir.resolve("login.properties"));
        store.remember("demo");

        store.forget();

        assertThat(store.rememberedUsername()).isEmpty();
    }

    @Test
    void oldFileFromThePreviousVersionIsIgnoredSafely() throws IOException {
        // The old format stored encrypted values and a "remember" flag.
        Path file = dir.resolve("login.properties");
        Files.writeString(file, "username=\npassword=\nremember=false\n");

        assertThat(new RememberMeStore(file).rememberedUsername()).isEmpty();
    }
}
