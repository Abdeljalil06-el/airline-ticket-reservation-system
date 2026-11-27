package airline.ticket.reservation.system.service;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * "Remember me" for the login screen. Only the username is stored: the original version also
 * saved the password, encrypted with AES using a key written in the source code, which anyone
 * could decrypt.
 */
public final class RememberMeStore {

    private static final String USERNAME = "username";

    private final Path file;

    public RememberMeStore(Path file) {
        this.file = file;
    }

    public Optional<String> rememberedUsername() {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty();
        }
        return Optional.ofNullable(props.getProperty(USERNAME)).filter(name -> !name.isBlank());
    }

    public void remember(String username) {
        Properties props = new Properties();
        props.setProperty(USERNAME, username);
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            props.store(out, "Remembered login (username only)");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void forget() {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
