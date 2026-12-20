package lt.viko.eif.astrukcinskas.grupinis_playground.service.authentication;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.io.InvalidObjectException;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import lt.viko.eif.astrukcinskas.grupinis_playground.repository.UsersRepository;

/**
 * Unit tests for missing registration and login data.
 */
class AuthenticationServiceEdgeCasesTest {

    private final UsersRepository usersRepository = mock(UsersRepository.class);
    private final AuthenticationService authenticationService = new AuthenticationService(
            usersRepository,
            mock(PasswordEncoder.class),
            mock(AuthenticationManager.class),
            mock(JwtService.class));

    @Test
    void registerThrowsWhenDataIsMissing() {
        assertThrows(InvalidObjectException.class, () -> authenticationService.register(null));

        verifyNoInteractions(usersRepository);
    }

    @Test
    void loginThrowsWhenDataIsMissing() {
        assertThrows(InvalidObjectException.class, () -> authenticationService.login(null));

        verifyNoInteractions(usersRepository);
    }
}
