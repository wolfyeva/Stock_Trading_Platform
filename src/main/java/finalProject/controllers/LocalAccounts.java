package finalProject.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local simulation profiles. Never write account data to the source tree. */
final class LocalAccounts {
    private static final int ITERATIONS = 600_000;
    private static final int SALT_LENGTH = 16;

    private LocalAccounts() {}

    private static Path profile(String name) throws IOException {
        // Keep arbitrary display names out of paths, including Windows reserved names.
        try {
            byte[] id = MessageDigest.getInstance("SHA-256").digest(name.getBytes(StandardCharsets.UTF_8));
            StringBuilder key = new StringBuilder();
            for (byte b : id) key.append(String.format("%02x", b));
            String override = System.getProperty("stock.demo.home");
            Path root = override == null ? Path.of(System.getProperty("user.home"), ".stock-trading-demo")
                                         : Path.of(override);
            return root.resolve(key.toString());
        } catch (GeneralSecurityException e) {
            throw new IOException(e);
        }
    }

    private static byte[] derive(String password, byte[] salt) throws IOException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IOException(e);
        } finally {
            spec.clearPassword();
        }
    }

    static boolean exists(String name) throws IOException {
        return Files.isRegularFile(profile(name).resolve("login"));
    }

    static boolean register(String name, String password) throws IOException {
        if (name.isBlank() || password.isEmpty()) return false;
        Path dir = Files.createDirectories(profile(name));
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive(password, salt);
        byte[] record = Arrays.copyOf(salt, salt.length + hash.length);
        System.arraycopy(hash, 0, record, salt.length, hash.length);
        try {
            Files.write(dir.resolve("login"), record, StandardOpenOption.CREATE_NEW);
            return true;
        } catch (FileAlreadyExistsException duplicate) {
            return false;
        }
    }

    static boolean matches(String name, String password) throws IOException {
        if (!exists(name)) return false;
        byte[] record = Files.readAllBytes(profile(name).resolve("login"));
        if (record.length != SALT_LENGTH + 32) return false;
        byte[] salt = Arrays.copyOf(record, SALT_LENGTH);
        return MessageDigest.isEqual(Arrays.copyOfRange(record, SALT_LENGTH, record.length),
                                     derive(password, salt));
    }

    static double balance(String name) throws IOException {
        Path path = profile(name).resolve("balance");
        try {
            return checkedBalance(Double.parseDouble(Files.readString(path)));
        } catch (NoSuchFileException firstLogin) {
            return 1000.0;
        } catch (NumberFormatException invalid) {
            throw new IOException("Invalid saved balance.", invalid);
        }
    }

    private static double checkedBalance(double balance) throws IOException {
        if (!Double.isFinite(balance)) throw new IOException("Balance must be finite.");
        return balance;
    }

    static void saveBalance(String name, double balance) throws IOException {
        Files.writeString(profile(name).resolve("balance"), Double.toString(checkedBalance(balance)));
    }
}
