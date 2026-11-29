package com.bridgelabz.fundoo_notes_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents note details returned safely by the notes API.
 * Excludes the owning User entity and exposes only note state and content.
 */

// UC9: Implement NoteService and NoteController for Create and Read Operations
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponseDto {

    private Long id;
    private String title;
    private String description;
    private boolean pinned;
    private boolean archived;
    private boolean trashed;
}
