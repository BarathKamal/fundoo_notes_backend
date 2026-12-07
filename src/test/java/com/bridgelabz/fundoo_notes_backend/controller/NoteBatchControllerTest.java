package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.batch.NoteBatchService;
import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests batch controller routes, response bodies, and service delegation.
 * Verifies job launch and status endpoints forward authorization headers.
 */
class NoteBatchControllerTest {
    private NoteBatchService service;
    private NoteBatchController controller;
    // Creates the controller with an isolated batch service mock.
    @BeforeEach void setUp() { service = mock(NoteBatchService.class); controller = new NoteBatchController(service); }
    // Confirms the controller maps to the note batch jobs base route.
    @Test void controllerHasExpectedBasePath() { assertEquals("/api/batch/jobs/notes", NoteBatchController.class.getAnnotation(RequestMapping.class).value()[0]); }
    // Confirms start returns HTTP 200 and the service result.
    @Test void startReturnsServiceResponse() { var expected = new BatchExecutionResponseDto(8L, "STARTED"); when(service.start("Bearer jwt")).thenReturn(expected); var response = controller.start("Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertSame(expected, response.getBody())); }
    // Confirms start delegates the authorization header.
    @Test void startDelegatesAuthorization() { when(service.start("Bearer jwt")).thenReturn(new BatchExecutionResponseDto()); controller.start("Bearer jwt"); verify(service).start("Bearer jwt"); }
    // Confirms status checks authorization and returns the requested execution.
    @Test void getStatusAuthorizesAndReturnsServiceResponse() { var expected = new BatchExecutionResponseDto(8L, "COMPLETED"); when(service.getStatus(8L)).thenReturn(expected); var response = controller.getStatus(8L, "Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertSame(expected, response.getBody())); verify(service).startStatusAuthorization("Bearer jwt"); verify(service).getStatus(8L); }
    // Confirms start and status routes use their expected HTTP mappings.
    @Test void methodsHaveExpectedHttpRoutes() throws NoSuchMethodException { assertAll(() -> assertEquals(0, NoteBatchController.class.getMethod("start", String.class).getAnnotation(PostMapping.class).value().length), () -> assertEquals("/{executionId}", NoteBatchController.class.getMethod("getStatus", Long.class, String.class).getAnnotation(GetMapping.class).value()[0])); }
}
