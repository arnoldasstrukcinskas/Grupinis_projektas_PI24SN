package lt.viko.eif.astrukcinskas.grupinis_playground.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.InvalidObjectException;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import lt.viko.eif.astrukcinskas.grupinis_playground.model.Analysis;
import lt.viko.eif.astrukcinskas.grupinis_playground.model.AppUser;
import lt.viko.eif.astrukcinskas.grupinis_playground.model.Hotel;
import lt.viko.eif.astrukcinskas.grupinis_playground.repository.AnalysisRepository;
import lt.viko.eif.astrukcinskas.grupinis_playground.repository.UsersRepository;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.AnalysisRequestDto;

/**
 * Unit tests for analysis lookup, removal and invalid input handling.
 */
class AnalysisServiceEdgeCasesTest {

    private AnalysisRepository analysisRepository;
    private HotelsService hotelsService;
    private OllamaService ollamaService;
    private UsersRepository usersRepository;
    private AnalysisService analysisService;

    @BeforeEach
    void setUp() {
        analysisRepository = mock(AnalysisRepository.class);
        hotelsService = mock(HotelsService.class);
        ollamaService = mock(OllamaService.class);
        usersRepository = mock(UsersRepository.class);
        analysisService = new AnalysisService(
                analysisRepository, hotelsService, ollamaService, usersRepository);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void generateAnalysisThrowsWhenRequestIsNull() {
        assertThrows(InvalidObjectException.class, () -> analysisService.generateAnalysis(null));

        verifyNoInteractions(ollamaService);
    }

    @Test
    void saveAnalysisThrowsWhenAnalysisIsAlreadySaved() throws Exception {
        Analysis analysis = analysisService.generateAnalysis(new AnalysisRequestDto());
        analysis.setId(5);
        when(analysisRepository.existsById(5)).thenReturn(true);

        assertThrows(InvalidObjectException.class, () -> analysisService.saveAnalysisInDb());

        verify(analysisRepository, never()).save(any(Analysis.class));
    }

    @Test
    void getAnalysisByIdReturnsExistingAnalysis() {
        Analysis analysis = existingAnalysis(5, List.of());

        assertSame(analysis, analysisService.getAnalysisById(5));
    }

    @Test
    void getAnalysisByIdThrowsWhenAnalysisDoesNotExist() {
        assertThrows(InvalidParameterException.class, () -> analysisService.getAnalysisById(99));
    }

    @Test
    void getAllUserAnalysisReturnsAnalysesOfAuthenticatedUser() {
        Analysis analysis = new Analysis();
        authenticatedUser("alice", analysis);

        assertEquals(List.of(analysis), analysisService.getAllUserAnalysis());
    }

    @Test
    void removeAnalysisThrowsWhenIdIsNotPositive() {
        assertThrows(InvalidParameterException.class, () -> analysisService.removeAnalysisFromDb(0));

        verify(analysisRepository, never()).deleteById(anyInt());
    }

    @Test
    void removeAnalysisDeletesAnalysisItsHotelsAndUserLink() throws Exception {
        Hotel hotel = new Hotel();
        hotel.setId(11);
        Analysis analysis = existingAnalysis(5, List.of(hotel));
        AppUser user = authenticatedUser("alice", analysis);

        int removedId = analysisService.removeAnalysisFromDb(5);

        assertEquals(5, removedId);
        assertTrue(user.getAnalyses().isEmpty());
        verify(usersRepository).save(user);
        verify(analysisRepository).deleteById(5);
        verify(hotelsService).removeHotelFromDb(11);
    }

    private Analysis existingAnalysis(int id, List<Hotel> hotels) {
        Analysis analysis = new Analysis();
        analysis.setId(id);
        analysis.setHotels(hotels);
        // AnalysisService currently checks usersRepository; analysisRepository is the correct one.
        when(usersRepository.existsById(id)).thenReturn(true);
        when(analysisRepository.existsById(id)).thenReturn(true);
        when(analysisRepository.getReferenceById(id)).thenReturn(analysis);
        return analysis;
    }

    private AppUser authenticatedUser(String username, Analysis analysis) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setAnalyses(new ArrayList<>(List.of(analysis)));
        when(usersRepository.findByUsername(username)).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password"));
        return user;
    }
}
