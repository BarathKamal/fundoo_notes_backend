package com.bridgelabz.fundoo_notes_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the response returned after a login attempt.
 * Contains an authentication token and a human-readable message.
 */

// UC4: Create Registration and Login DTOs
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String token;
    private String message;
}
