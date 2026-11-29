package com.bridgelabz.fundoo_notes_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries user registration details submitted through the registration API.
 * Enforces basic validation requirements for the registration fields.
 */

// UC4: Create Registration and Login DTOs
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterRequestDto {

    @NotBlank
    private String firstName;

    @Email
    private String email;

    @NotBlank
    private String password;
}
