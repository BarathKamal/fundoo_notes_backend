package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the row number, note, and validation data carried by import results.
 * Covers valid results, rejected rows, and empty or absent values.
 */
class NoteExcelImportResultTest {
    // Returns the provided source row number.
    @Test void exposesRowNumber() { assertEquals(4, new NoteExcelImportResult(4, null, List.of()).getRowNumber()); }
    // Returns the note associated with a successful row.
    @Test void exposesImportedNote() { Note note = new Note(); assertSame(note, new NoteExcelImportResult(1, note, List.of()).getNote()); }
    // Returns all validation errors for a rejected row.
    @Test void exposesValidationErrors() { assertEquals(List.of("title required"), new NoteExcelImportResult(2, null, List.of("title required")).getValidationErrors()); }
    // Supports a result with no note when a row is rejected.
    @Test void rejectedResultCanHaveNoNote() { assertNull(new NoteExcelImportResult(3, null, List.of("invalid")).getNote()); }
    // Supports successful results with no validation errors.
    @Test void successfulResultCanHaveNoErrors() { assertTrue(new NoteExcelImportResult(5, new Note(), List.of()).getValidationErrors().isEmpty()); }
}
