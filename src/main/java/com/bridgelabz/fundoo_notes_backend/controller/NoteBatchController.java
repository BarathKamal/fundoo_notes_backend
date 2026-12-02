package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.batch.NoteBatchService;
import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes controlled endpoints for starting and monitoring the note batch job.
 * JWT validation and duplicate-run protection are delegated to the batch service.
 */

// UC19: Excel Integration
// UC18: Spring Batch Integration
@RestController
@RequestMapping("/api/batch/jobs/notes")
public class NoteBatchController {

    private final NoteBatchService noteBatchService;

    // Injects the note batch execution service.
    public NoteBatchController(NoteBatchService noteBatchService) {
        this.noteBatchService = noteBatchService;
    }

    // Starts the note-processing batch job and returns execution details.
    @PostMapping
    public ResponseEntity<BatchExecutionResponseDto> start(
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(noteBatchService.start(authorizationHeader));
    }

    // Retrieves the status of a note batch execution by its ID.
    @GetMapping("/{executionId}")
    public ResponseEntity<BatchExecutionResponseDto> getStatus(
            @PathVariable Long executionId,
            @RequestHeader("Authorization") String authorizationHeader) {
        noteBatchService.startStatusAuthorization(authorizationHeader);
        return ResponseEntity.ok(noteBatchService.getStatus(executionId));
    }
}
