package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests note creation and retrieval using mocked repositories and JWT parsing.
 * Covers ownership, initial state, missing users, and entity-to-DTO mapping.
 */
class NoteServiceImplTest {
    private NoteRepository notes;
    private UserRepository users;
    private TokenUtil tokens;
    private NoteServiceImpl service;
    // Creates the service with isolated note, user, and token mocks.
    @BeforeEach void setUp() { notes = mock(NoteRepository.class); users = mock(UserRepository.class); tokens = mock(TokenUtil.class); service = new NoteServiceImpl(notes, users, tokens); }
    // Confirms creation saves a note and returns its response fields.
    @Test void createNoteReturnsSavedNote() { User owner = new User(); owner.setId(7L); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.of(owner)); when(notes.save(any(Note.class))).thenAnswer(invocation -> { Note note = invocation.getArgument(0); note.setId(3L); return note; }); var response = service.createNote(new NoteRequestDto("Title", "Details"), "Bearer jwt"); assertAll(() -> assertEquals(3L, response.getId()), () -> assertEquals("Title", response.getTitle()), () -> assertEquals("Details", response.getDescription())); }
    // Confirms newly created notes start with every state flag disabled.
    @Test void createNoteStartsInDefaultState() { User owner = new User(); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.of(owner)); when(notes.save(any(Note.class))).thenAnswer(invocation -> invocation.getArgument(0)); service.createNote(new NoteRequestDto("Title", null), "Bearer jwt"); verify(notes).save(argThat(note -> !note.isPinned() && !note.isArchived() && !note.isTrashed() && note.getUser() == owner)); }
    // Confirms creation rejects a token whose user does not exist.
    @Test void createNoteRejectsMissingOwner() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.createNote(new NoteRequestDto("Title", null), "Bearer jwt")); verify(notes, never()).save(any()); }
    // Confirms retrieval maps owned note entities into response DTOs.
    @Test void getAllNotesMapsRepositoryResults() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); Note note = new Note(); note.setId(3L); note.setTitle("Title"); note.setDescription("Details"); when(notes.findByUserId(7L)).thenReturn(List.of(note)); var result = service.getAllNotes("Bearer jwt"); assertAll(() -> assertEquals(1, result.size()), () -> assertEquals(3L, result.get(0).getId()), () -> assertEquals("Title", result.get(0).getTitle())); }
    // Confirms retrieval returns an empty collection when the user has no notes.
    @Test void getAllNotesReturnsEmptyList() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(notes.findByUserId(7L)).thenReturn(List.of()); assertTrue(service.getAllNotes("Bearer jwt").isEmpty()); }
    // Confirms retrieval scopes the repository query to the token's user ID.
    @Test void getAllNotesQueriesAuthenticatedOwner() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(notes.findByUserId(7L)).thenReturn(List.of()); service.getAllNotes("Bearer jwt"); verify(notes).findByUserId(7L); }
}
