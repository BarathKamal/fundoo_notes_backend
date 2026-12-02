package com.bridgelabz.fundoo_notes_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carries the email address used to request a password-reset OTP.
 * OTP delivery is handled outside this use case.
 */

// UC17: Token and OTP Caching
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetRequestDto {

    @Email
    @NotBlank
    private String email;
}
