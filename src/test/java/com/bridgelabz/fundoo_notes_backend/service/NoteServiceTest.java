package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the note service interface contract for CRUD and lifecycle actions.
 * Verifies all operations expose the expected request and response types.
 */
class NoteServiceTest {
    // Confirms creation accepts its request and authorization token.
    @Test void createHasExpectedSignature() throws NoSuchMethodException { assertArrayEquals(new Class<?>[]{NoteRequestDto.class, String.class}, NoteService.class.getMethod("createNote", NoteRequestDto.class, String.class).getParameterTypes()); }
    // Confirms list and single-note reads return the expected response types.
    @Test void readOperationsReturnExpectedTypes() throws NoSuchMethodException { assertAll(() -> assertEquals(List.class, NoteService.class.getMethod("getAllNotes", String.class).getReturnType()), () -> assertEquals(NoteResponseDto.class, NoteService.class.getMethod("getNoteById", Long.class, String.class).getReturnType())); }
    // Confirms note updates accept the ID, update DTO, and authorization.
    @Test void updateHasExpectedSignature() throws NoSuchMethodException { Method method = NoteService.class.getMethod("updateNote", Long.class, NoteUpdateRequestDto.class, String.class); assertAll(() -> assertEquals(NoteResponseDto.class, method.getReturnType()), () -> assertEquals(3, method.getParameterCount())); }
    // Confirms deletion accepts a note ID and authorization token.
    @Test void deleteHasExpectedSignature() throws NoSuchMethodException { Method method = NoteService.class.getMethod("deleteNote", Long.class, String.class); assertAll(() -> assertEquals(void.class, method.getReturnType()), () -> assertEquals(2, method.getParameterCount())); }
    // Confirms all three state mutation operations are declared.
    @Test void declaresPinArchiveAndTrash() { assertAll(() -> assertDoesNotThrow(() -> NoteService.class.getMethod("pinNote", Long.class, String.class)), () -> assertDoesNotThrow(() -> NoteService.class.getMethod("archiveNote", Long.class, String.class)), () -> assertDoesNotThrow(() -> NoteService.class.getMethod("trashNote", Long.class, String.class))); }
}
