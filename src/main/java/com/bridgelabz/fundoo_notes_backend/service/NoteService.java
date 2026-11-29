package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;

import java.util.List;

/**
 * Defines note creation and retrieval operations for authenticated users.
 * Authentication is supplied to service methods through the Authorization header.
 */

// UC9: Implement NoteService and NoteController for Create and Read Operations
public interface NoteService {

    // Creates a note owned by the user identified by the Authorization token.
    NoteResponseDto createNote(NoteRequestDto requestDto, String authorizationHeader);

    // Retrieves all notes owned by the user identified by the Authorization token.
    List<NoteResponseDto> getAllNotes(String authorizationHeader);
}
