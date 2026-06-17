package asuHelloWorldJavaFX;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Unit tests for {@link InvitationCode#generateOTP()}.
 *
 * These tests pin the security-relevant properties of the one-time invitation
 * code generator: fixed length, numeric-only, zero-padded, and high uniqueness
 * across many draws (a proxy for using SecureRandom rather than a constant).
 *
 * @author Genelle Jenkins
 */
class InvitationCodeTest {

    private static final Pattern SIX_DIGITS = Pattern.compile("\\d{6}");

    @Test
    @DisplayName("OTP is always exactly six characters")
    void otpIsSixCharsLong() {
        for (int i = 0; i < 1000; i++) {
            assertEquals(6, InvitationCode.generateOTP().length(),
                "OTP must be zero-padded to six digits");
        }
    }

    @Test
    @DisplayName("OTP contains only digits (zero-padded)")
    void otpIsNumericAndZeroPadded() {
        for (int i = 0; i < 1000; i++) {
            String otp = InvitationCode.generateOTP();
            assertTrue(SIX_DIGITS.matcher(otp).matches(),
                "OTP must match six digits, got: " + otp);
        }
    }

    @Test
    @DisplayName("OTPs are highly unique across many draws")
    void otpsAreSufficientlyUnique() {
        int draws = 5000;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < draws; i++) {
            seen.add(InvitationCode.generateOTP());
        }
        // With a 6-digit space (~1e6) and 5000 draws, collisions are rare;
        // require >99% distinct as a guard against a degenerate generator.
        assertTrue(seen.size() > draws * 0.99,
            "Expected >99% unique codes, got " + seen.size() + "/" + draws);
    }

    @Test
    @DisplayName("Generator does not return a constant value")
    void otpIsNotConstant() {
        String first = InvitationCode.generateOTP();
        boolean varied = false;
        for (int i = 0; i < 50; i++) {
            if (!InvitationCode.generateOTP().equals(first)) {
                varied = true;
                break;
            }
        }
        assertTrue(varied, "Generator must not return a constant code");
    }
}
