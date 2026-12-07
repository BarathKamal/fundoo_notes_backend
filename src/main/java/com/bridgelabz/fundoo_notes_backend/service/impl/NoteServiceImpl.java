package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.NoteNotFoundException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq.NoteCreatedEvent;
import com.bridgelabz.fundoo_notes_backend.messaging.rabbitmq.NoteCreatedProducer;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implements note creation and retrieval operations using authenticated user identity.
 * Maps persisted Note entities to API-safe response DTOs.
 */

// UC16: Note CRUD and Redis Caching
// UC16: Spring Caching
// UC14: Implement RabbitMQ-Based Asynchronous Messaging
// UC11: Add Logging Statements at Important Service Points
// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
// UC9: Implement NoteService and NoteController for Create and Read Operations
@Service
public class NoteServiceImpl implements NoteService {

    private static final Logger log = LoggerFactory.getLogger(NoteServiceImpl.class);

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final TokenUtil tokenUtil;
    private final NoteCreatedProducer noteCreatedProducer;

    // Injects note persistence, user lookup, and JWT parsing dependencies.
    public NoteServiceImpl(NoteRepository noteRepository,
                           UserRepository userRepository,
                           TokenUtil tokenUtil,
                           NoteCreatedProducer noteCreatedProducer) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.tokenUtil = tokenUtil;
        this.noteCreatedProducer = noteCreatedProducer;
    }

    // Creates a note owned by the authenticated user identified in the token.
    @Override
    public NoteResponseDto createNote(NoteRequestDto requestDto, String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Note creation rejected because user ID {} was not found", userId);
                    return new UserNotFoundException("User not found");
                });

        Note note = new Note();
        note.setTitle(requestDto.getTitle());
        note.setDescription(requestDto.getDescription());
        note.setPinned(false);
        note.setArchived(false);
        note.setTrashed(false);
        note.setUser(user);

        log.debug("Creating note for user ID {}", userId);
        Note savedNote = noteRepository.save(note);
        noteCreatedProducer.publishNoteCreated(new NoteCreatedEvent(savedNote.getId(), userId));
        log.info("Note created with note ID {} for user ID {}", savedNote.getId(), userId);
        return toResponseDto(savedNote);
    }

    // Retrieves all notes owned by the authenticated user identified in the token.
    @Cacheable(cacheNames = "notesByUser", key = "@tokenUtil.extractUserId(#authorizationHeader)")
    @Override
    public List<NoteResponseDto> getAllNotes(String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        List<NoteResponseDto> notes = noteRepository.findByUserId(userId).stream()
                .map(this::toResponseDto)
                .toList();
        log.info("Retrieved {} note(s) for user ID {}", notes.size(), userId);
        return notes;
    }

    // Retrieves one owned note and caches it under the authenticated user and note IDs.
    @Cacheable(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#authorizationHeader) + ':' + #noteId")
    @Override
    public NoteResponseDto getNoteById(Long noteId, String authorizationHeader) {
        return toResponseDto(findOwnedNote(noteId, authorizationHeader));
    }

    // Updates editable fields on an owned note and refreshes its cache entry.
    @CachePut(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#authorizationHeader) + ':' + #noteId")
    @Override
    public NoteResponseDto updateNote(Long noteId,
                                      NoteUpdateRequestDto requestDto,
                                      String authorizationHeader) {
        Note note = findOwnedNote(noteId, authorizationHeader);
        note.setTitle(requestDto.getTitle());
        note.setDescription(requestDto.getDescription());
        Note savedNote = noteRepository.save(note);
        log.info("Updated note ID {} for authenticated owner", noteId);
        return toResponseDto(savedNote);
    }

    // Permanently deletes an owned note and evicts its cache entry.
    @CacheEvict(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#authorizationHeader) + ':' + #noteId")
    @Override
    public void deleteNote(Long noteId, String authorizationHeader) {
        Note note = findOwnedNote(noteId, authorizationHeader);
        noteRepository.delete(note);
        log.info("Deleted note ID {} for authenticated owner", noteId);
    }

    // Finds an owned note or rejects missing and foreign-note access consistently.
    private Note findOwnedNote(Long noteId, String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> {
                    log.warn("Note ID {} was not found for user ID {}", noteId, userId);
                    return new NoteNotFoundException("Note not found");
                });

        if (!note.getUser().getId().equals(userId)) {
            log.warn("User ID {} attempted to access note ID {} owned by another user", userId, noteId);
            throw new NoteNotFoundException("Note not found");
        }
        return note;
    }

    // Toggles only the pinned state of a note owned by the authenticated user.
    @CachePut(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#token) + ':' + #noteId")
    @Override
    public NoteResponseDto pinNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setPinned(!note.isPinned());
        Note savedNote = noteRepository.save(note);
        log.info("Toggled pinned state to {} for note ID {}", savedNote.isPinned(), noteId);
        return toResponseDto(savedNote);
    }

    // Toggles only the archived state of a note owned by the authenticated user.
    @CachePut(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#token) + ':' + #noteId")
    @Override
    public NoteResponseDto archiveNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setArchived(!note.isArchived());
        Note savedNote = noteRepository.save(note);
        log.info("Toggled archived state to {} for note ID {}", savedNote.isArchived(), noteId);
        return toResponseDto(savedNote);
    }

    // Toggles only the trashed state of a note owned by the authenticated user.
    @CachePut(cacheNames = "noteById", key = "@tokenUtil.extractUserId(#token) + ':' + #noteId")
    @Override
    public NoteResponseDto trashNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setTrashed(!note.isTrashed());
        Note savedNote = noteRepository.save(note);
        log.info("Toggled trashed state to {} for note ID {}", savedNote.isTrashed(), noteId);
        return toResponseDto(savedNote);
    }

    // Maps a Note entity to a response DTO without exposing the User entity.
    private NoteResponseDto toResponseDto(Note note) {
        return new NoteResponseDto(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.isPinned(),
                note.isArchived(),
                note.isTrashed()
        );
    }
}
