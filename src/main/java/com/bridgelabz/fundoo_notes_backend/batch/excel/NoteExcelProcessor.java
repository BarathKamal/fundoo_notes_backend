package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow;
import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates Excel note rows and converts valid rows into Note entities.
 * Invalid rows are returned with row numbers and validation errors for writer handling.
 */

// UC19: Excel Integration
public class NoteExcelProcessor implements ItemProcessor<NoteExcelRow, NoteExcelImportResult> {

    private final UserRepository userRepository;

    // Injects the repository used to resolve the note owner email.
    public NoteExcelProcessor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Validates required fields and creates a Note entity for a valid owner row.
    @Override
    public NoteExcelImportResult process(NoteExcelRow row) {
        List<String> errors = new ArrayList<>();

        if (row.getTitle() == null || row.getTitle().trim().isEmpty()) {
            errors.add("title is required");
        }
        if (row.getOwnerEmail() == null || row.getOwnerEmail().trim().isEmpty()) {
            errors.add("owner email is required");
        }

        if (!errors.isEmpty()) {
            return new NoteExcelImportResult(row.getRowNumber(), null, errors);
        }

        User user = userRepository.findByEmail(row.getOwnerEmail().trim()).orElse(null);
        if (user == null) {
            errors.add("owner email does not match an existing user");
            return new NoteExcelImportResult(row.getRowNumber(), null, errors);
        }

        Note note = new Note();
        note.setTitle(row.getTitle().trim());
        note.setDescription(row.getDescription());
        note.setPinned(row.getPinned() != null && row.getPinned());
        note.setArchived(row.getArchived() != null && row.getArchived());
        note.setTrashed(row.getTrashed() != null && row.getTrashed());
        note.setUser(user);

        return new NoteExcelImportResult(row.getRowNumber(), note, List.of());
    }
}
