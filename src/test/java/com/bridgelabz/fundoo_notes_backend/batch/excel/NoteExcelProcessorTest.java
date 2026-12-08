package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.Chunk;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UC19 Excel parsing, validation, persistence, and malformed files.
 * It uses isolated mocks and temporary workbook files without connecting to real services.
 */

// UC19: Excel Integration
class NoteExcelProcessorTest {

    private Path temporaryWorkbook;

    // Cleans up the temporary workbook created by an Excel test.
    @AfterEach
    void cleanUp() throws Exception {
        if (temporaryWorkbook != null) {
            Files.deleteIfExists(temporaryWorkbook);
        }
    }

    // Successfully parses a valid workbook row and processor output.
    @Test
    void successfullyProcessesValidExcelRow() throws Exception {
        temporaryWorkbook = createWorkbook(true);

        NoteExcelReader reader = new NoteExcelReader(temporaryWorkbook.toString());
        NoteExcelRow row = reader.read();
        reader.closeWorkbook();

        assertEquals("Imported title", row.getTitle());
        assertEquals("owner@example.com", row.getOwnerEmail());

        User owner = new User();
        owner.setId(1L);
        owner.setEmail("owner@example.com");

        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));

        NoteExcelImportResult result = new NoteExcelProcessor(userRepository).process(row);

        assertNull(result.getValidationErrors().stream().findAny().orElse(null));
        assertNotNull(result.getNote());
        assertEquals(owner, result.getNote().getUser());
    }

    // Rejects a row with missing title and owner email without creating a Note.
    @Test
    void rejectsInvalidRowAndLogsValidationErrors() {
        NoteExcelRow row = new NoteExcelRow();
        row.setRowNumber(3);

        UserRepository userRepository = mock(UserRepository.class);
        NoteExcelImportResult result = new NoteExcelProcessor(userRepository).process(row);

        assertNull(result.getNote());
        assertEquals(2, result.getValidationErrors().size());
    }

    // Verifies valid processed rows persist through the configured Note writer.
    @Test
    void writerPersistsValidRowsAndRejectsInvalidRows() {
        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteExcelWriter writer = new NoteExcelWriter(noteRepository);

        User owner = new User();
        owner.setId(1L);

        Note note = new Note();
        note.setId(10L);
        note.setTitle("Persisted import");
        note.setUser(owner);

        when(noteRepository.save(any(Note.class))).thenReturn(note);

        writer.write(Chunk.of(new NoteExcelImportResult(
                2,
                note,
                java.util.List.of()
        )));

        org.mockito.Mockito.verify(noteRepository).save(note);

        writer.write(Chunk.of(new NoteExcelImportResult(
                3,
                null,
                java.util.List.of("title is required")
        )));
        org.mockito.Mockito.verifyNoMoreInteractions(noteRepository);
    }

    // Rejects empty workbook files instead of producing a batch row.
    @Test
    void rejectsEmptyWorkbook() throws Exception {
        temporaryWorkbook = createWorkbook(false);

        NoteExcelReader reader = new NoteExcelReader(temporaryWorkbook.toString());
        assertNull(reader.read());
        reader.closeWorkbook();
    }

    // Rejects malformed workbook content as an invalid Excel input.
    @Test
    void rejectsMalformedExcelFile() throws Exception {
        temporaryWorkbook = Files.createTempFile("malformed-excel-", ".xlsx");
        Files.writeString(temporaryWorkbook, "this is not an Excel workbook");

        assertThrows(Exception.class,
                () -> new NoteExcelReader(temporaryWorkbook.toString()));
    }

    // Creates a valid or header-only workbook for test reader scenarios.
    private Path createWorkbook(boolean withData) throws Exception {
        Path path = Files.createTempFile("note-excel-test-", ".xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Notes");
            XSSFRow header = sheet.createRow(0);
            header.createCell(0).setCellValue("title");
            header.createCell(1).setCellValue("description");
            header.createCell(2).setCellValue("ownerEmail");
            header.createCell(3).setCellValue("pinned");
            header.createCell(4).setCellValue("archived");
            header.createCell(5).setCellValue("trashed");

            if (withData) {
                XSSFRow row = sheet.createRow(1);
                row.createCell(0).setCellValue("Imported title");
                row.createCell(1).setCellValue("Imported description");
                row.createCell(2).setCellValue("owner@example.com");
                row.createCell(3).setCellValue(false);
                row.createCell(4).setCellValue(false);
                row.createCell(5).setCellValue(false);
            }

            try (java.io.FileOutputStream output = new java.io.FileOutputStream(path.toFile())) {
                workbook.write(output);
            }
        }
        return path;
    }
}
