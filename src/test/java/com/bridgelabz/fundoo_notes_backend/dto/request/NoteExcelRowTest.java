package com.bridgelabz.fundoo_notes_backend.dto.request;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Excel row DTO fields and default validation state.
 * Covers constructor forms, mutable fields, and row validation errors.
 */
class NoteExcelRowTest {
    // Initializes an empty row with an error list.
    @Test void noArgConstructorInitializesErrors() { assertNotNull(new NoteExcelRow().getValidationErrors()); }
    // Initializes all supplied fields through the generated constructor.
    @Test void allArgConstructorCopiesValues() { NoteExcelRow row = new NoteExcelRow(2,"title","desc","a@b.com",true,false,false,List.of("issue")); assertEquals(2,row.getRowNumber()); assertEquals("title",row.getTitle()); }
    // Updates and returns the title field.
    @Test void titleCanBeUpdated() { NoteExcelRow row = new NoteExcelRow(); row.setTitle("Reminder"); assertEquals("Reminder",row.getTitle()); }
    // Updates and returns the owner email field.
    @Test void ownerCanBeUpdated() { NoteExcelRow row = new NoteExcelRow(); row.setOwnerEmail("owner@example.com"); assertEquals("owner@example.com",row.getOwnerEmail()); }
    // Updates and returns the optional state flags and validation list.
    @Test void stateAndErrorsCanBeUpdated() { NoteExcelRow row = new NoteExcelRow(); row.setPinned(true); row.setValidationErrors(List.of("invalid")); assertTrue(row.getPinned()); assertEquals(1,row.getValidationErrors().size()); }
}
