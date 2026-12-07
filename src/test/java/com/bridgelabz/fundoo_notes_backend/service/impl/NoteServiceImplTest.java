package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.NoteNotFoundException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq.NoteCreatedProducer;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.annotation.Cacheable;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests authenticated note CRUD and lifecycle operations with mocked dependencies.
 * Covers owner checks, cache metadata, event publication, and state preservation.
 */
class NoteServiceImplTest {
    private NoteRepository notes;
    private UserRepository users;
    private TokenUtil tokens;
    private NoteCreatedProducer producer;
    private NoteServiceImpl service;
    // Creates the service with isolated persistence, token, and event mocks.
    @BeforeEach void setUp() { notes = mock(NoteRepository.class); users = mock(UserRepository.class); tokens = mock(TokenUtil.class); producer = mock(NoteCreatedProducer.class); service = new NoteServiceImpl(notes, users, tokens, producer); }
    // Confirms creation saves a default-state note, publishes its event, and maps its response.
    @Test void createNotePersistsPublishesAndReturnsNote() { User owner = new User(); owner.setId(7L); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.of(owner)); when(notes.save(any(Note.class))).thenAnswer(invocation -> { Note note = invocation.getArgument(0); note.setId(3L); return note; }); var response = service.createNote(new NoteRequestDto("Title", "Details"), "Bearer jwt"); assertAll(() -> assertEquals(3L, response.getId()), () -> assertEquals("Title", response.getTitle()), () -> assertEquals("Details", response.getDescription()), () -> assertFalse(response.isPinned()), () -> assertFalse(response.isArchived()), () -> assertFalse(response.isTrashed())); verify(producer).publishNoteCreated(argThat(event -> event.getNoteId().equals(3L) && event.getUserId().equals(7L))); }
    // Confirms creation rejects a token whose user does not exist.
    @Test void createNoteRejectsMissingOwner() { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); when(users.findById(7L)).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.createNote(new NoteRequestDto("Title", null), "Bearer jwt")); verify(notes, never()).save(any()); verifyNoInteractions(producer); }
    // Confirms note listing maps records and is marked cacheable.
    @Test void getAllNotesMapsAndCachesResults() throws NoSuchMethodException { when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); Note note = new Note(); note.setId(3L); note.setTitle("Title"); when(notes.findByUserId(7L)).thenReturn(List.of(note)); var result = service.getAllNotes("Bearer jwt"); assertAll(() -> assertEquals(1, result.size()), () -> assertEquals(3L, result.get(0).getId()), () -> assertEquals("Title", result.get(0).getTitle()), () -> assertNotNull(NoteServiceImpl.class.getMethod("getAllNotes", String.class).getAnnotation(Cacheable.class))); }
    // Confirms an owned note can be retrieved by ID.
    @Test void getNoteByIdReturnsOwnedNote() { Note note = ownedNote(); note.setTitle("Title"); when(notes.findById(3L)).thenReturn(Optional.of(note)); assertEquals("Title", service.getNoteById(3L, "Bearer jwt").getTitle()); }
    // Confirms updates change content while preserving lifecycle flags.
    @Test void updateNotePreservesNoteState() { Note note = ownedNote(); note.setPinned(true); note.setArchived(true); note.setTrashed(false); when(notes.findById(3L)).thenReturn(Optional.of(note)); when(notes.save(note)).thenReturn(note); var result = service.updateNote(3L, new NoteUpdateRequestDto("Updated", "Details"), "Bearer jwt"); assertAll(() -> assertEquals("Updated", result.getTitle()), () -> assertEquals("Details", result.getDescription()), () -> assertTrue(result.isPinned()), () -> assertTrue(result.isArchived()), () -> assertFalse(result.isTrashed())); }
    // Confirms deletion removes an owned note from the repository.
    @Test void deleteNoteRemovesOwnedNote() { Note note = ownedNote(); when(notes.findById(3L)).thenReturn(Optional.of(note)); service.deleteNote(3L, "Bearer jwt"); verify(notes).delete(note); }
    // Confirms all state toggles work for an owned note.
    @Test void stateOperationsToggleTheirFlags() { Note note = ownedNote(); when(notes.findById(3L)).thenReturn(Optional.of(note)); when(notes.save(note)).thenReturn(note); assertAll(() -> assertTrue(service.pinNote(3L, "Bearer jwt").isPinned()), () -> assertTrue(service.archiveNote(3L, "Bearer jwt").isArchived()), () -> assertTrue(service.trashNote(3L, "Bearer jwt").isTrashed())); }
    // Creates a note owned by the user represented by the test token.
    private Note ownedNote() { User owner = new User(); owner.setId(7L); Note note = new Note(); note.setId(3L); note.setUser(owner); when(tokens.extractUserId("Bearer jwt")).thenReturn(7L); return note; }
}
