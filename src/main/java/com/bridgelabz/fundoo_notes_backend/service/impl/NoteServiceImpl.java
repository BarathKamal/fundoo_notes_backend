package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.NoteNotFoundException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implements note creation and retrieval operations using authenticated user identity.
 * Maps persisted Note entities to API-safe response DTOs.
 */

// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
// UC9: Implement NoteService and NoteController for Create and Read Operations
@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final TokenUtil tokenUtil;

    // Injects note persistence, user lookup, and JWT parsing dependencies.
    public NoteServiceImpl(NoteRepository noteRepository,
                           UserRepository userRepository,
                           TokenUtil tokenUtil) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.tokenUtil = tokenUtil;
    }

    // Creates a note owned by the authenticated user identified in the token.
    @Override
    public NoteResponseDto createNote(NoteRequestDto requestDto, String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Note note = new Note();
        note.setTitle(requestDto.getTitle());
        note.setDescription(requestDto.getDescription());
        note.setPinned(false);
        note.setArchived(false);
        note.setTrashed(false);
        note.setUser(user);

        Note savedNote = noteRepository.save(note);
        return toResponseDto(savedNote);
    }

    // Retrieves all notes owned by the authenticated user identified in the token.
    @Override
    public List<NoteResponseDto> getAllNotes(String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        return noteRepository.findByUserId(userId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    // Finds an owned note or rejects missing and foreign-note access consistently.
    private Note findOwnedNote(Long noteId, String authorizationHeader) {
        Long userId = tokenUtil.extractUserId(authorizationHeader);
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NoteNotFoundException("Note not found"));

        if (!note.getUser().getId().equals(userId)) {
            throw new NoteNotFoundException("Note not found");
        }
        return note;
    }

    // Toggles only the pinned state of a note owned by the authenticated user.
    @Override
    public NoteResponseDto pinNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setPinned(!note.isPinned());
        return toResponseDto(noteRepository.save(note));
    }

    // Toggles only the archived state of a note owned by the authenticated user.
    @Override
    public NoteResponseDto archiveNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setArchived(!note.isArchived());
        return toResponseDto(noteRepository.save(note));
    }

    // Toggles only the trashed state of a note owned by the authenticated user.
    @Override
    public NoteResponseDto trashNote(Long noteId, String token) {
        Note note = findOwnedNote(noteId, token);
        note.setTrashed(!note.isTrashed());
        return toResponseDto(noteRepository.save(note));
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
