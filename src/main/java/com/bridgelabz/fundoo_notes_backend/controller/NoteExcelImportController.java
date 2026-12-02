package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.batch.excel.NoteExcelImportService;
import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Exposes multipart Excel note import and batch execution status endpoints.
 * JWT validation is performed by the existing batch import service.
 */

// UC19: Excel Integration
@RestController
@RequestMapping("/api/batch/excel/notes")
public class NoteExcelImportController {

    private final NoteExcelImportService importService;

    // Injects the Excel note import service.
    public NoteExcelImportController(NoteExcelImportService importService) {
        this.importService = importService;
    }

    // Starts an Excel note import and returns the Batch execution status.
    @PostMapping("/upload")
    public ResponseEntity<BatchExecutionResponseDto> upload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String authorizationHeader) throws IOException {
        return ResponseEntity.ok(importService.importNotes(file, authorizationHeader));
    }

    // Retrieves the status of an Excel note import execution.
    @GetMapping("/{executionId}")
    public ResponseEntity<BatchExecutionResponseDto> getStatus(
            @PathVariable Long executionId,
            @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(importService.getStatus(executionId, authorizationHeader));
    }
}
