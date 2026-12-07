package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the note service interface contract for create and read operations.
 * Verifies request, authorization, and response types for each operation.
 */
class NoteServiceTest {
    // Confirms the service declares note creation.
    @Test void declaresCreateNote() { assertDoesNotThrow(() -> NoteService.class.getMethod("createNote", NoteRequestDto.class, String.class)); }
    // Confirms note creation returns a note response.
    @Test void createReturnsNoteResponse() throws NoSuchMethodException { assertEquals(NoteResponseDto.class, createMethod().getReturnType()); }
    // Confirms note creation accepts a request and authorization header.
    @Test void createAcceptsRequestAndAuthorization() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{NoteRequestDto.class, String.class}, createMethod().getParameterTypes()); }
    // Confirms the service declares note retrieval.
    @Test void declaresGetAllNotes() { assertDoesNotThrow(() -> NoteService.class.getMethod("getAllNotes", String.class)); }
    // Confirms note retrieval returns response DTOs in a list.
    @Test void getAllNotesReturnsList() throws NoSuchMethodException { assertEquals(List.class, NoteService.class.getMethod("getAllNotes", String.class).getReturnType()); }
    // Confirms all three note state operations are part of the contract.
    @Test void declaresPinArchiveAndTrashOperations() { assertAll(() -> assertDoesNotThrow(() -> NoteService.class.getMethod("pinNote", Long.class, String.class)), () -> assertDoesNotThrow(() -> NoteService.class.getMethod("archiveNote", Long.class, String.class)), () -> assertDoesNotThrow(() -> NoteService.class.getMethod("trashNote", Long.class, String.class))); }
    // Locates the note creation contract.
    private Method createMethod() throws NoSuchMethodException { return NoteService.class.getMethod("createNote", NoteRequestDto.class, String.class); }
}
