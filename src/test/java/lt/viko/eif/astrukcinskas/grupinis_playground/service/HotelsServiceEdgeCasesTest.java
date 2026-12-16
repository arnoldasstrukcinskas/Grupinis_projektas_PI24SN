package lt.viko.eif.astrukcinskas.grupinis_playground.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.InvalidParameterException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import lt.viko.eif.astrukcinskas.grupinis_playground.repository.HotelsRepository;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.HotelDto;

/**
 * Unit tests for missing hotels, empty lists and the in-memory hotel list.
 */
class HotelsServiceEdgeCasesTest {

    private HotelsRepository hotelsRepository;
    private HotelsService hotelsService;

    @BeforeEach
    void setUp() {
        hotelsRepository = mock(HotelsRepository.class);
        hotelsService = new HotelsService();
        ReflectionTestUtils.setField(hotelsService, "hotelsRepository", hotelsRepository);
    }

    @Test
    void removeHotelThrowsWhenHotelDoesNotExist() {
        when(hotelsRepository.existsById(7)).thenReturn(false);

        assertThrows(InvalidParameterException.class, () -> hotelsService.removeHotelFromDb(7));

        verify(hotelsRepository, never()).deleteById(anyInt());
    }

    @Test
    void addHotelsToDbReturnsEmptyListForEmptyInput() {
        assertTrue(hotelsService.addHotelsToDb(List.of()).isEmpty());
    }

    @Test
    void setHotelsStoresHotelsInMemory() {
        List<HotelDto> hotels = List.of(new HotelDto());

        hotelsService.setHotels(hotels);

        assertSame(hotels, hotelsService.getHotels());
    }
}
