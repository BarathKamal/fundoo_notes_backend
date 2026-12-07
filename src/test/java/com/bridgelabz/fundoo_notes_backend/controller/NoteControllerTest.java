package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests note controller status codes, response bodies, and service delegation.
 * Covers create and list endpoints with the supplied authorization header.
 */
class NoteControllerTest {
    private NoteService service;
    private NoteController controller;
    // Creates the controller with an isolated note service mock.
    @BeforeEach void setUp() { service = mock(NoteService.class); controller = new NoteController(service); }
    // Confirms create responds with HTTP 201.
    @Test void createReturnsCreatedStatus() { when(service.createNote(any(), anyString())).thenReturn(new NoteResponseDto()); assertEquals(HttpStatus.CREATED, controller.createNote(new NoteRequestDto("Title", null), "Bearer jwt").getStatusCode()); }
    // Confirms create returns the service response body.
    @Test void createReturnsServiceBody() { var expected = new NoteResponseDto(3L, "Title", null, false, false, false); when(service.createNote(any(), anyString())).thenReturn(expected); assertSame(expected, controller.createNote(new NoteRequestDto("Title", null), "Bearer jwt").getBody()); }
    // Confirms create forwards the request and authorization header.
    @Test void createDelegatesRequestAndHeader() { var request = new NoteRequestDto("Title", null); when(service.createNote(request, "Bearer jwt")).thenReturn(new NoteResponseDto()); controller.createNote(request, "Bearer jwt"); verify(service).createNote(request, "Bearer jwt"); }
    // Confirms list responds with HTTP 200.
    @Test void getAllNotesReturnsOkStatus() { when(service.getAllNotes("Bearer jwt")).thenReturn(List.of()); assertEquals(HttpStatus.OK, controller.getAllNotes("Bearer jwt").getStatusCode()); }
    // Confirms list returns the service's note collection.
    @Test void getAllNotesReturnsServiceBody() { var expected = List.of(new NoteResponseDto()); when(service.getAllNotes("Bearer jwt")).thenReturn(expected); assertSame(expected, controller.getAllNotes("Bearer jwt").getBody()); }
    // Confirms list forwards the authorization header.
    @Test void getAllNotesDelegatesHeader() { when(service.getAllNotes("Bearer jwt")).thenReturn(List.of()); controller.getAllNotes("Bearer jwt"); verify(service).getAllNotes("Bearer jwt"); }
    // Confirms all state endpoints return success and delegate note IDs and tokens.
    @Test void stateEndpointsReturnOkAndDelegate() { when(service.pinNote(1L, "Bearer jwt")).thenReturn(new NoteResponseDto()); when(service.archiveNote(2L, "Bearer jwt")).thenReturn(new NoteResponseDto()); when(service.trashNote(3L, "Bearer jwt")).thenReturn(new NoteResponseDto()); assertAll(() -> assertEquals(HttpStatus.OK, controller.pinNote(1L, "Bearer jwt").getStatusCode()), () -> assertEquals(HttpStatus.OK, controller.archiveNote(2L, "Bearer jwt").getStatusCode()), () -> assertEquals(HttpStatus.OK, controller.trashNote(3L, "Bearer jwt").getStatusCode())); verify(service).pinNote(1L, "Bearer jwt"); verify(service).archiveNote(2L, "Bearer jwt"); verify(service).trashNote(3L, "Bearer jwt"); }
}
