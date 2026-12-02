package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * Represents the result of validating and processing one Excel note row.
 * Keeps valid Note entities and invalid row details separate.
 */

// UC19: Excel Integration
@Getter
@AllArgsConstructor
public class NoteExcelImportResult {

    private final int rowNumber;
    private final Note note;
    private final List<String> validationErrors;
}
