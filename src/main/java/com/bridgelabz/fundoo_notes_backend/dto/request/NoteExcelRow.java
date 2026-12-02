package com.bridgelabz.fundoo_notes_backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one parsed row from the note Excel import file.
 * Tracks row location and validation errors separately from persisted note fields.
 */

// UC19: Excel Integration
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteExcelRow {

    private int rowNumber;
    private String title;
    private String description;
    private String ownerEmail;
    private Boolean pinned;
    private Boolean archived;
    private Boolean trashed;
    private List<String> validationErrors = new ArrayList<>();
}
