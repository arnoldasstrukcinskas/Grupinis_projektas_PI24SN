package lt.viko.eif.astrukcinskas.grupinis_playground.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.InvalidObjectException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.HotelRequestDto;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.ExternalApiService;

/**
 * Unit tests for hotel and location endpoint error responses.
 */
class ExternalApiControllerTest {

    private ExternalApiService externalApiService;
    private ExternalApiController controller;

    @BeforeEach
    void setUp() {
        externalApiService = mock(ExternalApiService.class);
        controller = new ExternalApiController();
        ReflectionTestUtils.setField(controller, "externalApiService", externalApiService);
    }

    @Test
    void getLocationsReturnsBadRequestForBlankLocation() {
        var response = controller.getLocations(" ");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(externalApiService);
    }

    @Test
    void getHotelsReturnsBadRequestWhenServiceRejectsRequest() throws Exception {
        HotelRequestDto request = new HotelRequestDto();
        when(externalApiService.getHotels(request)).thenThrow(new InvalidObjectException("missing data"));

        var response = controller.getHotels(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
