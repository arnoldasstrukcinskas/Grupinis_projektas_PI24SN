package lt.viko.eif.astrukcinskas.grupinis_playground.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.InvalidObjectException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;

import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.AuthDTO.LoginDto;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.AuthDTO.RegisterDto;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.authentication.AuthenticationService;

/**
 * Unit tests for register, login and logout endpoint responses.
 */
class AuthenticationControllerTest {

    private AuthenticationService authenticationService;
    private AuthenticationController controller;

    @BeforeEach
    void setUp() {
        authenticationService = mock(AuthenticationService.class);
        controller = new AuthenticationController(mock(AuthenticationManager.class), authenticationService);
    }

    @Test
    void registerReturnsOkWithUsername() throws Exception {
        RegisterDto request = new RegisterDto();
        when(authenticationService.register(request)).thenReturn("alice");

        var response = controller.register(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User registered: alice", response.getBody());
    }

    @Test
    void loginReturnsBadRequestWhenServiceRejectsData() throws Exception {
        LoginDto request = new LoginDto();
        when(authenticationService.login(request)).thenThrow(new InvalidObjectException("missing data"));

        var response = controller.login(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void logoutReturnsUnauthorizedForBlankToken() {
        var response = controller.logout(" ");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(authenticationService);
    }
}
