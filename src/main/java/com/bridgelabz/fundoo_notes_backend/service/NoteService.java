package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;

import java.util.List;

/**
 * Defines note creation and retrieval operations for authenticated users.
 * Authentication is supplied to service methods through the Authorization header.
 */

// UC16: Note CRUD and Redis Caching
// UC16: Spring Caching
// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
// UC9: Implement NoteService and NoteController for Create and Read Operations
public interface NoteService {

    // Creates a note owned by the user identified by the Authorization token.
    NoteResponseDto createNote(NoteRequestDto requestDto, String authorizationHeader);

    // Retrieves all notes owned by the user identified by the Authorization token.
    List<NoteResponseDto> getAllNotes(String authorizationHeader);

    // Retrieves one owned note by ID using the authenticated user's token.
    NoteResponseDto getNoteById(Long noteId, String authorizationHeader);

    // Updates editable fields of an owned note.
    NoteResponseDto updateNote(Long noteId, NoteUpdateRequestDto requestDto, String authorizationHeader);

    // Permanently deletes an owned note.
    void deleteNote(Long noteId, String authorizationHeader);

    // Toggles the pinned state of an owned note.
    NoteResponseDto pinNote(Long noteId, String token);

    // Toggles the archived state of an owned note.
    NoteResponseDto archiveNote(Long noteId, String token);

    // Toggles the trashed state of an owned note.
    NoteResponseDto trashNote(Long noteId, String token);
}
