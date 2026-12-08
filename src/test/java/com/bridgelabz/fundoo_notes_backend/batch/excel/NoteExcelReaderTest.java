package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests workbook row reading, mapping, and end-of-file behavior.
 * Uses temporary XLSX files so no external spreadsheet is required.
 */
class NoteExcelReaderTest {
    private Path file;
    // Removes the temporary workbook after each reader test.
    @AfterEach void cleanUp() throws Exception { if(file!=null) Files.deleteIfExists(file); }
    // Maps the spreadsheet columns into a note row DTO.
    @Test void mapsColumnsToFields() throws Exception { makeWorkbook(true); NoteExcelReader reader=new NoteExcelReader(file.toString()); NoteExcelRow row=reader.read(); reader.closeWorkbook(); assertEquals("title",row.getTitle()); assertEquals("owner@example.com",row.getOwnerEmail()); }
    // Returns no data when a workbook has only its header.
    @Test void returnsNullAfterHeaderOnlyWorkbook() throws Exception { makeWorkbook(false); NoteExcelReader reader=new NoteExcelReader(file.toString()); assertNull(reader.read()); }
    // Parses true and false text in note state columns.
    @Test void parsesStateFlags() throws Exception { makeWorkbook(true); NoteExcelRow row=new NoteExcelReader(file.toString()).read(); assertTrue(row.getPinned()); assertFalse(row.getArchived()); }
    // Skips blank rows before returning the next populated row.
    @Test void skipsBlankRows() throws Exception { makeWorkbook(true); try(XSSFWorkbook book=new XSSFWorkbook(Files.newInputStream(file))){book.getSheetAt(0).createRow(2); try(var out=Files.newOutputStream(file)){book.write(out);}} NoteExcelRow row=new NoteExcelReader(file.toString()).read(); assertEquals("title",row.getTitle()); }
    // Rejects a path that does not refer to a readable workbook.
    @Test void rejectsMissingWorkbook() { assertThrows(Exception.class,()->new NoteExcelReader("missing-test-workbook.xlsx")); }
    // Creates a workbook with a header and optional sample row.
    private void makeWorkbook(boolean data) throws Exception { file=Files.createTempFile("notes-test-",".xlsx"); try(XSSFWorkbook book=new XSSFWorkbook();var out=Files.newOutputStream(file)){var sheet=book.createSheet(); sheet.createRow(0).createCell(0).setCellValue("title"); if(data){var row=sheet.createRow(1); row.createCell(0).setCellValue("title"); row.createCell(1).setCellValue("description"); row.createCell(2).setCellValue("owner@example.com"); row.createCell(3).setCellValue("true"); row.createCell(4).setCellValue("false");} book.write(out);} }
}
