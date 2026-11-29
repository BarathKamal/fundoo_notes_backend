package com.bridgelabz.fundoo_notes_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries user login credentials submitted through the login API.
 * Provides validation constraints for the email and password fields.
 */

// UC4: Create Registration and Login DTOs
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {

    @Email
    private String email;

    @NotBlank
    private String password;
}
