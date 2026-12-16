package lt.viko.eif.astrukcinskas.grupinis_playground.service.authentication;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.JwtException;

/**
 * Unit tests for forged tokens and blacklist isolation.
 */
class JwtServiceEdgeCasesTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void extractUsernameThrowsWhenPayloadIsSwapped() {
        String[] alice = jwtService.generateToken("alice").split("\\.");
        String[] bob = jwtService.generateToken("bob").split("\\.");
        String forgedToken = alice[0] + "." + bob[1] + "." + alice[2];

        assertThrows(JwtException.class, () -> jwtService.extractUsername(forgedToken));
    }

    @Test
    void blacklistingOneTokenDoesNotAffectAnother() {
        jwtService.toBlackList("first-token");

        assertFalse(jwtService.isBlacklisted("second-token"));
    }
}
