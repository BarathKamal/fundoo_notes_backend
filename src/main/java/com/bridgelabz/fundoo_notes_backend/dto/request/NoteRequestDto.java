package com.bridgelabz.fundoo_notes_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries note creation details submitted through the notes API.
 * Requires a non-blank title while allowing an optional description.
 */

// UC9: Implement NoteService and NoteController for Create and Read Operations
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteRequestDto {

    @NotBlank
    private String title;

    private String description;
}
