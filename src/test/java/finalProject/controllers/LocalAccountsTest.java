package finalProject.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class LocalAccountsTest {
    private static final String HOME = "stock.demo.home";

    @TempDir
    Path temp;
    private Path profiles;
    private String previousHome;
    private final String password = UUID.randomUUID().toString();

    @BeforeEach
    void useTemporaryProfiles() {
        profiles = temp.resolve("demo profiles");
        previousHome = System.setProperty(HOME, profiles.toString());
    }

    @AfterEach
    void restoreProfileSetting() {
        if (previousHome == null) {
            System.clearProperty(HOME);
        } else {
            System.setProperty(HOME, previousHome);
        }
    }

    @Test
    void rejectsMissingCredentialsAndUnknownUsers() throws IOException {
        assertFalse(LocalAccounts.register("  ", password));
        assertFalse(LocalAccounts.register("demo", ""));
        assertFalse(LocalAccounts.exists("demo"));
        assertFalse(LocalAccounts.matches("demo", password));
    }

    @Test
    void duplicateRegistrationCannotReplaceThePassword() throws IOException {
        String replacement = UUID.randomUUID().toString();
        assertTrue(LocalAccounts.register("demo", password));
        assertTrue(LocalAccounts.exists("demo"));
        assertFalse(LocalAccounts.register("demo", replacement));
        assertFalse(LocalAccounts.matches("demo", replacement));
        assertTrue(LocalAccounts.matches("demo", password));
    }

    @Test
    void savesBalancesIndependentlyAcrossProfileStores() throws IOException {
        assertTrue(LocalAccounts.register("alice", password));
        assertTrue(LocalAccounts.register("bob", password));
        assertEquals(1000.0, LocalAccounts.balance("alice"));
        LocalAccounts.saveBalance("alice", 812.25);
        assertEquals(1000.0, LocalAccounts.balance("bob"));

        System.setProperty(HOME, temp.resolve("other").toString());
        assertFalse(LocalAccounts.exists("alice"));
        System.setProperty(HOME, profiles.toString());
        assertEquals(812.25, LocalAccounts.balance("alice"));
    }

    @Test
    void sharedPasswordProducesDistinctNonPlaintextRecords() throws IOException {
        assertTrue(LocalAccounts.register("first", password));
        assertTrue(LocalAccounts.register("second", password));
        Path[] dirs = profileDirectories();
        assertEquals(2, dirs.length);
        byte[] first = Files.readAllBytes(dirs[0].resolve("login"));
        byte[] second = Files.readAllBytes(dirs[1].resolve("login"));
        assertFalse(Arrays.equals(first, second));
        assertFalse(new String(first, StandardCharsets.ISO_8859_1).contains(password));
        assertFalse(new String(second, StandardCharsets.ISO_8859_1).contains(password));
    }

    @Test
    void displayNamesCannotEscapeTheProfileDirectory() throws IOException {
        String name = "../示範/CON";
        assertTrue(LocalAccounts.register(name, password));
        LocalAccounts.saveBalance(name, 42.25);
        assertFalse(Files.exists(temp.resolve("示範")));
        Path[] dirs = profileDirectories();
        assertEquals(1, dirs.length);
        assertTrue(Files.isRegularFile(dirs[0].resolve("login")));
        assertTrue(Files.isRegularFile(dirs[0].resolve("balance")));
        assertEquals(42.25, LocalAccounts.balance(name));
    }

    @Test
    void rejectsATruncatedLoginRecord() throws IOException {
        assertTrue(LocalAccounts.register("demo", password));
        Path[] dirs = profileDirectories();
        assertEquals(1, dirs.length);
        Files.write(dirs[0].resolve("login"), new byte[3]);
        assertFalse(LocalAccounts.matches("demo", password));
    }

    private Path[] profileDirectories() throws IOException {
        try (var paths = Files.list(profiles)) {
            return paths.filter(Files::isDirectory).toArray(Path[]::new);
        }
    }

    @Test
    void malformedBalanceIsReportedAsAnIoErrorWithoutResettingIt() throws IOException {
        assertTrue(LocalAccounts.register("demo", password));
        Path file = profileDirectories()[0].resolve("balance");
        for (String value : new String[] {"", "not a number", "NaN", "Infinity", "-Infinity"}) {
            Files.writeString(file, value);
            assertThrows(IOException.class, () -> LocalAccounts.balance("demo"));
            assertEquals(value, Files.readString(file));
        }
    }

    @Test
    void nonFiniteBalanceCannotOverwriteTheLastSavedBalance() throws IOException {
        assertTrue(LocalAccounts.register("demo", password));
        LocalAccounts.saveBalance("demo", -12.25);
        for (double value : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IOException.class, () -> LocalAccounts.saveBalance("demo", value));
            assertEquals(-12.25, LocalAccounts.balance("demo"));
        }
    }
}
