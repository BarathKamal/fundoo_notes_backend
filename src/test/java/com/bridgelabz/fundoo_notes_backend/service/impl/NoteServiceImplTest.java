package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.NoteNotFoundException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq.NoteCreatedEvent;
import com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq.NoteCreatedProducer;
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
 * Tests note creation, retrieval, and state updates with mocked collaborators.
 * Covers ownership enforcement, initial state, toggles, and response mapping.
 */
class NoteServiceImplTest {
    private NoteRepository notes;
    private UserRepository users;
    private TokenUtil tokens;
    private NoteCreatedProducer noteCreatedProducer;
    private NoteServiceImpl service;
    // Creates an isolated service with mocked repositories and token parsing.
    @BeforeEach void setUp() { notes = mock(NoteRepository.class); users = mock(UserRepository.class); tokens = mock(TokenUtil.class); noteCreatedProducer = mock(NoteCreatedProducer.class); service = new NoteServiceImpl(notes, users, tokens, noteCreatedProducer); }
    // Confirms creation saves a note and returns its response content.
    @Test void createNoteReturnsSavedNote() { User owner = new User(); owner.setId(7L); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.of(owner)); when(notes.save(any(Note.class))).thenAnswer(invocation -> { Note note = invocation.getArgument(0); note.setId(3L); return note; }); var response = service.createNote(new NoteRequestDto("Title", "Details"), "Bearer jwt"); assertAll(() -> assertEquals(3L, response.getId()), () -> assertEquals("Title", response.getTitle()), () -> assertEquals("Details", response.getDescription())); verify(noteCreatedProducer).publishNoteCreated(argThat(event -> event.getNoteId().equals(3L) && event.getUserId().equals(7L))); }
    // Confirms new notes start with disabled flags and the correct owner.
    @Test void createNoteStartsInDefaultState() { User owner = new User(); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.of(owner)); when(notes.save(any(Note.class))).thenAnswer(invocation -> invocation.getArgument(0)); service.createNote(new NoteRequestDto("Title", null), "Bearer jwt"); verify(notes).save(argThat(note -> !note.isPinned() && !note.isArchived() && !note.isTrashed() && note.getUser() == owner)); }
    // Confirms creation rejects a token whose user does not exist.
    @Test void createNoteRejectsMissingOwner() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.createNote(new NoteRequestDto("Title", null), "Bearer jwt")); verify(notes, never()).save(any()); verifyNoInteractions(noteCreatedProducer); }
    // Confirms retrieval maps persisted note fields into response DTOs.
    @Test void getAllNotesMapsRepositoryResults() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); Note note = new Note(); note.setId(3L); note.setTitle("Title"); when(notes.findByUserId(7L)).thenReturn(List.of(note)); var result = service.getAllNotes("Bearer jwt"); assertAll(() -> assertEquals(1, result.size()), () -> assertEquals(3L, result.get(0).getId()), () -> assertEquals("Title", result.get(0).getTitle())); }
    // Confirms pin toggles only after confirming note ownership.
    @Test void pinNoteTogglesOwnedNote() { Note note = ownedNote(); when(notes.findById(3L)).thenReturn(Optional.of(note)); when(notes.save(note)).thenReturn(note); var result = service.pinNote(3L, "Bearer jwt"); assertAll(() -> assertTrue(result.isPinned()), () -> assertFalse(result.isArchived()), () -> assertFalse(result.isTrashed())); }
    // Confirms archive toggles only after confirming note ownership.
    @Test void archiveNoteTogglesOwnedNote() { Note note = ownedNote(); when(notes.findById(3L)).thenReturn(Optional.of(note)); when(notes.save(note)).thenReturn(note); var result = service.archiveNote(3L, "Bearer jwt"); assertAll(() -> assertTrue(result.isArchived()), () -> assertFalse(result.isPinned()), () -> assertFalse(result.isTrashed())); }
    // Confirms trash toggles only after confirming note ownership.
    @Test void trashNoteTogglesOwnedNote() { Note note = ownedNote(); when(notes.findById(3L)).thenReturn(Optional.of(note)); when(notes.save(note)).thenReturn(note); var result = service.trashNote(3L, "Bearer jwt"); assertAll(() -> assertTrue(result.isTrashed()), () -> assertFalse(result.isPinned()), () -> assertFalse(result.isArchived())); }
    // Creates a note owned by the user ID represented by the test token.
    private Note ownedNote() { User owner = new User(); owner.setId(7L); Note note = new Note(); note.setId(3L); note.setUser(owner); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); return note; }
}
