package lt.viko.eif.astrukcinskas.grupinis_playground.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.io.InvalidObjectException;
import java.security.InvalidParameterException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.HotelRequestDto;

/**
 * Unit tests for request validation: invalid requests must never reach the external API.
 */
class ExternalApiServiceTest {

    private RestClient restClient;
    private HotelsService hotelsService;
    private ExternalApiService externalApiService;

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        hotelsService = mock(HotelsService.class);
        externalApiService = new ExternalApiService(restClient, "test-key", hotelsService);
    }

    @Test
    void getHotelsThrowsWhenDestinationIdIsMissing() {
        HotelRequestDto request = validRequest();
        request.setDestinationId(0);

        assertRequestIsRejected(request);
    }

    @Test
    void getHotelsThrowsWhenCheckInDateIsBlank() {
        HotelRequestDto request = validRequest();
        request.setCheckInDate(" ");

        assertRequestIsRejected(request);
    }

    @Test
    void getHotelsThrowsWhenCheckOutDateIsNull() {
        HotelRequestDto request = validRequest();
        request.setCheckOutDate(null);

        assertRequestIsRejected(request);
    }

    @Test
    void getHotelsThrowsWhenAdultsNumberIsNotPositive() {
        HotelRequestDto request = validRequest();
        request.setAdultsNumber(0);

        assertRequestIsRejected(request);
    }

    @Test
    void getLocationsThrowsWhenNameIsBlank() {
        assertThrows(InvalidParameterException.class, () -> externalApiService.getLocations("  "));

        verifyNoInteractions(restClient);
    }

    private void assertRequestIsRejected(HotelRequestDto request) {
        assertThrows(InvalidObjectException.class, () -> externalApiService.getHotels(request));
        verifyNoInteractions(restClient, hotelsService);
    }

    private HotelRequestDto validRequest() {
        HotelRequestDto request = new HotelRequestDto();
        request.setDestinationId(100);
        request.setCheckInDate("2027-01-10");
        request.setCheckOutDate("2027-01-12");
        request.setRoomNumber(1);
        request.setAdultsNumber(2);
        return request;
    }
}
