package com.bridgelabz.fundoo_notes_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries editable note fields for updating an existing note.
 * Preserves the note's pinned, archived, and trashed states.
 */

// UC16: Note CRUD and Redis Caching
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteUpdateRequestDto {

    @NotBlank
    private String title;

    private String description;
}
