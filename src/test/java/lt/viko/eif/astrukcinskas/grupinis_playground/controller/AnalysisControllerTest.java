package lt.viko.eif.astrukcinskas.grupinis_playground.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.InvalidObjectException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import lt.viko.eif.astrukcinskas.grupinis_playground.model.Analysis;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.AnalysisService;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.DTO.AnalysisRequestDto;
import lt.viko.eif.astrukcinskas.grupinis_playground.service.HotelsService;

/**
 * Unit tests for analysis endpoint status codes and bodies.
 */
class AnalysisControllerTest {

    private AnalysisService analysisService;
    private AnalysisController controller;

    @BeforeEach
    void setUp() {
        analysisService = mock(AnalysisService.class);
        controller = new AnalysisController(analysisService, mock(HotelsService.class));
    }

    @Test
    void generateAnalysisReturnsOkWithAnalysis() throws Exception {
        AnalysisRequestDto request = new AnalysisRequestDto();
        Analysis analysis = new Analysis();
        when(analysisService.generateAnalysis(request)).thenReturn(analysis);

        var response = controller.generateAnalysis(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(analysis, response.getBody());
    }

    @Test
    void saveAnalysisReturnsBadRequestWithMessageWhenAlreadySaved() throws Exception {
        when(analysisService.saveAnalysisInDb()).thenThrow(new InvalidObjectException("already saved"));

        var response = controller.saveAnalysis();

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("already saved", response.getBody());
    }

    @Test
    void getAnalysisByIdReturnsBadRequestForNonPositiveId() throws Exception {
        var response = controller.getAnalysisById(0);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(analysisService);
    }

    @Test
    void removeAnalysisReturnsBadRequestForNegativeId() {
        var response = controller.removeAnalysisFromDb(-1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(analysisService);
    }
}
