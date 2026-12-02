package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.infrastructure.item.ItemReader;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Reads note rows from an uploaded Excel workbook using Apache POI.
 * Returns one spreadsheet row at a time for chunk processing.
 */

// UC19: Excel Integration
public class NoteExcelReader implements ItemReader<NoteExcelRow> {

    private final XSSFWorkbook workbook;
    private final Iterator<Row> rows;

    // Opens the workbook and prepares to read rows after the header.
    public NoteExcelReader(String filePath) throws IOException {
        this.workbook = new XSSFWorkbook(new FileInputStream(filePath));
        XSSFSheet sheet = workbook.getSheetAt(0);
        this.rows = sheet.iterator();
        if (rows.hasNext()) {
            rows.next();
        }
    }

    // Reads the next populated spreadsheet row and maps recognized columns.
    @Override
    public NoteExcelRow read() {
        if (!rows.hasNext()) {
            closeWorkbook();
            return null;
        }

        Row row = rows.next();
        if (isEmptyRow(row)) {
            return read();
        }

        DataFormatter formatter = new DataFormatter();
        NoteExcelRow excelRow = new NoteExcelRow();
        excelRow.setRowNumber(row.getRowNum() + 1);
        excelRow.setTitle(formatter.formatCellValue(row.getCell(0)));
        excelRow.setDescription(formatter.formatCellValue(row.getCell(1)));
        excelRow.setOwnerEmail(formatter.formatCellValue(row.getCell(2)));
        excelRow.setPinned(parseBoolean(formatter.formatCellValue(row.getCell(3))));
        excelRow.setArchived(parseBoolean(formatter.formatCellValue(row.getCell(4))));
        excelRow.setTrashed(parseBoolean(formatter.formatCellValue(row.getCell(5))));
        return excelRow;
    }

    // Determines whether a spreadsheet row contains no populated cells.
    private boolean isEmptyRow(Row row) {
        if (row == null) {
            return true;
        }
        for (Cell cell : row) {
            if (cell != null && !cell.toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // Parses spreadsheet boolean text while preserving missing values.
    private Boolean parseBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Boolean.parseBoolean(value.trim())
                || value.trim().equalsIgnoreCase("1");
    }

    // Closes the workbook after the reader reaches the end of the sheet.
    public void closeWorkbook() {
        try {
            workbook.close();
        } catch (IOException ignored) {
        }
    }
}
