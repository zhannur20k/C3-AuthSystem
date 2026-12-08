package security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public interface PasswordHasher {

    String generateSalt();

    String hash(String password, String salt);

    default boolean verify(String password, String salt, String expectedHash) {
        byte[] actual = hash(password, salt).getBytes(StandardCharsets.UTF_8);
        byte[] expected = expectedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }
}
