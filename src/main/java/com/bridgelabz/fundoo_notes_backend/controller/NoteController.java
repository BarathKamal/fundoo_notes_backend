package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.NoteUpdateRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes REST endpoints for authenticated note creation and retrieval.
 * Delegates JWT extraction and note persistence to the note service layer.
 */

// UC16: Note CRUD and Redis Caching
// UC10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
// UC9: Implement NoteService and NoteController for Create and Read Operations
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    // Injects the service used to process note API requests.
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    // Creates a note and returns HTTP 201 with the saved note details.
    @PostMapping
    public ResponseEntity<NoteResponseDto> createNote(
            @Valid @RequestBody NoteRequestDto requestDto,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(noteService.createNote(requestDto, authorizationHeader));
    }

    // Toggles the pinned state of an owned note and returns HTTP 200.
    @PatchMapping("/{noteId}/pin")
    public ResponseEntity<NoteResponseDto> pinNote(
            @PathVariable Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.pinNote(noteId, authorizationHeader));
    }

    // Toggles the archived state of an owned note and returns HTTP 200.
    @PatchMapping("/{noteId}/archive")
    public ResponseEntity<NoteResponseDto> archiveNote(
            @PathVariable Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.archiveNote(noteId, authorizationHeader));
    }

    // Toggles the trashed state of an owned note and returns HTTP 200.
    @PatchMapping("/{noteId}/trash")
    public ResponseEntity<NoteResponseDto> trashNote(
            @PathVariable Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.trashNote(noteId, authorizationHeader));
    }

    // Retrieves one owned note by ID and returns HTTP 200.
    @GetMapping("/{noteId}")
    public ResponseEntity<NoteResponseDto> getNoteById(
            @PathVariable Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.getNoteById(noteId, authorizationHeader));
    }

    // Updates editable fields on an owned note and returns HTTP 200.
    @PutMapping("/{noteId}")
    public ResponseEntity<NoteResponseDto> updateNote(
            @PathVariable Long noteId,
            @Valid @RequestBody NoteUpdateRequestDto requestDto,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.updateNote(noteId, requestDto, authorizationHeader));
    }

    // Permanently deletes an owned note and returns HTTP 204.
    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {
        noteService.deleteNote(noteId, authorizationHeader);
        return ResponseEntity.noContent().build();
    }

    // Retrieves notes owned by the authenticated user and returns HTTP 200.
    @GetMapping
    public ResponseEntity<List<NoteResponseDto>> getAllNotes(
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.getAllNotes(authorizationHeader));
    }
}
