package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.NoteResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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

    // Retrieves notes owned by the authenticated user and returns HTTP 200.
    @GetMapping
    public ResponseEntity<List<NoteResponseDto>> getAllNotes(
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteService.getAllNotes(authorizationHeader));
    }
}
