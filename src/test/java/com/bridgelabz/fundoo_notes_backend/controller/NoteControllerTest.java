package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests note controller CRUD and state endpoints with a mocked service.
 * Verifies HTTP statuses, response bodies, and forwarding of IDs and tokens.
 */
class NoteControllerTest {
    private NoteService service;
    private NoteController controller;
    // Creates the controller with an isolated note service mock.
    @BeforeEach void setUp() { service = mock(NoteService.class); controller = new NoteController(service); }
    // Confirms create and list endpoints return expected responses and delegate.
    @Test void createAndListEndpointsDelegateAndReturnResponses() { var request = new NoteRequestDto("Title", null); var created = new NoteResponseDto(3L, "Title", null, false, false, false); when(service.createNote(request, "Bearer jwt")).thenReturn(created); var createResponse = controller.createNote(request, "Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.CREATED, createResponse.getStatusCode()), () -> assertSame(created, createResponse.getBody())); when(service.getAllNotes("Bearer jwt")).thenReturn(List.of(created)); var listResponse = controller.getAllNotes("Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, listResponse.getStatusCode()), () -> assertEquals(List.of(created), listResponse.getBody())); verify(service).createNote(request, "Bearer jwt"); verify(service).getAllNotes("Bearer jwt"); }
    // Confirms the individual note endpoint returns the requested service result.
    @Test void getNoteByIdReturnsServiceResult() { var expected = new NoteResponseDto(3L, "Title", null, false, false, false); when(service.getNoteById(3L, "Bearer jwt")).thenReturn(expected); var response = controller.getNoteById(3L, "Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertSame(expected, response.getBody())); }
    // Confirms updates pass the note ID, request, and authorization header.
    @Test void updateNoteDelegatesRequestAndReturnsResponse() { var request = new NoteUpdateRequestDto("New title", "Details"); var expected = new NoteResponseDto(3L, "New title", "Details", false, false, false); when(service.updateNote(3L, request, "Bearer jwt")).thenReturn(expected); var response = controller.updateNote(3L, request, "Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertSame(expected, response.getBody())); verify(service).updateNote(3L, request, "Bearer jwt"); }
    // Confirms deletion delegates and returns HTTP 204.
    @Test void deleteNoteReturnsNoContent() { assertEquals(HttpStatus.NO_CONTENT, controller.deleteNote(3L, "Bearer jwt").getStatusCode()); verify(service).deleteNote(3L, "Bearer jwt"); }
    // Confirms all note state endpoints return success and delegate IDs.
    @Test void stateEndpointsReturnOkAndDelegate() { when(service.pinNote(1L, "Bearer jwt")).thenReturn(new NoteResponseDto()); when(service.archiveNote(2L, "Bearer jwt")).thenReturn(new NoteResponseDto()); when(service.trashNote(3L, "Bearer jwt")).thenReturn(new NoteResponseDto()); assertAll(() -> assertEquals(HttpStatus.OK, controller.pinNote(1L, "Bearer jwt").getStatusCode()), () -> assertEquals(HttpStatus.OK, controller.archiveNote(2L, "Bearer jwt").getStatusCode()), () -> assertEquals(HttpStatus.OK, controller.trashNote(3L, "Bearer jwt").getStatusCode())); verify(service).pinNote(1L, "Bearer jwt"); verify(service).archiveNote(2L, "Bearer jwt"); verify(service).trashNote(3L, "Bearer jwt"); }
    // Confirms the controller exposes the notes API path.
    @Test void controllerHasExpectedBasePath() { assertEquals("/api/notes", NoteController.class.getAnnotation(org.springframework.web.bind.annotation.RequestMapping.class).value()[0]); }
}
