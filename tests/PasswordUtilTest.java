package asuHelloWorldJavaFX;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PasswordUtil}: passwords are never stored in plaintext,
 * each hash is salted, and verification accepts only the right password.
 *
 * @author Genelle Jenkins
 */
class PasswordUtilTest {

    @Test
    @DisplayName("Hash never contains the plaintext password")
    void hashDoesNotContainPlaintext() {
        String h = PasswordUtil.hash("CorrectHorse42!");
        assertFalse(h.contains("CorrectHorse42!"));
        assertTrue(PasswordUtil.isHashed(h));
    }

    @Test
    @DisplayName("Correct password verifies; wrong password does not")
    void verifyAcceptsOnlyCorrectPassword() {
        String h = PasswordUtil.hash("s3cret-pass");
        assertTrue(PasswordUtil.verify("s3cret-pass", h));
        assertFalse(PasswordUtil.verify("s3cret-pasS", h));
        assertFalse(PasswordUtil.verify("", h));
    }

    @Test
    @DisplayName("Same password hashes differently each time (random salt)")
    void hashesAreSalted() {
        assertNotEquals(PasswordUtil.hash("same"), PasswordUtil.hash("same"));
    }

    @Test
    @DisplayName("Plaintext or malformed stored values never verify")
    void plaintextAndMalformedRejected() {
        assertFalse(PasswordUtil.verify("hunter2", "hunter2"));
        assertFalse(PasswordUtil.verify("x", "pbkdf2_sha256$abc$$"));
        assertFalse(PasswordUtil.verify("x", null));
    }
}
