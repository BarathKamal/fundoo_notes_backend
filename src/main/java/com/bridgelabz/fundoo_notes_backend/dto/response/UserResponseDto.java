package com.bridgelabz.fundoo_notes_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents safe user details returned to API consumers.
 * It intentionally excludes the user's password from the response.
 */

// UC4: Create Registration and Login DTOs
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String firstName;
    private String email;
}
