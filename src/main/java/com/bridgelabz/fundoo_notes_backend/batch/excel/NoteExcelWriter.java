package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Persists valid processed Excel notes and logs invalid row details.
 * Invalid rows are not discarded silently and are never saved.
 */

// UC19: Excel Integration
public class NoteExcelWriter implements ItemWriter<NoteExcelImportResult> {

    private static final Logger log = LoggerFactory.getLogger(NoteExcelWriter.class);

    private final NoteRepository noteRepository;

    // Injects the repository used to persist valid imported notes.
    public NoteExcelWriter(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    // Saves valid rows and logs invalid row numbers with validation errors.
    @Override
    public void write(Chunk<? extends NoteExcelImportResult> chunk) {
        chunk.getItems().forEach(result -> {
            if (result.getValidationErrors() != null && !result.getValidationErrors().isEmpty()) {
                log.warn("Excel import rejected row {}: {}",
                        result.getRowNumber(),
                        String.join(", ", result.getValidationErrors()));
                return;
            }

            if (result.getNote() != null) {
                noteRepository.save(result.getNote());
                log.info("Excel import saved note from row {}", result.getRowNumber());
            }
        });
    }
}
