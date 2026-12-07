package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetConfirmDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetRequestDto;
import com.bridgelabz.fundoo_notes_backend.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Exposes password-reset request and confirmation endpoints backed by Redis OTP caching.
 * Requests trigger email delivery while response bodies never expose OTP values.
 */

// UC17: Token and OTP Caching
@RestController
@RequestMapping("/api/users/password-reset")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    // Injects the reusable password-reset service.
    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    // Requests generation and caching of a password-reset OTP.
    @PostMapping("/request")
    public ResponseEntity<Map<String, String>> requestReset(@Valid @RequestBody PasswordResetRequestDto requestDto) {
        passwordResetService.requestReset(requestDto.getEmail());
        return ResponseEntity.ok(Map.of("message", "Password reset OTP requested"));
    }

    // Validates the Redis-cached OTP and replaces the user's password.
    @PostMapping("/confirm")
    public ResponseEntity<Map<String, String>> confirmReset(@Valid @RequestBody PasswordResetConfirmDto requestDto) {
        passwordResetService.resetPassword(
                requestDto.getEmail(),
                requestDto.getOtp(),
                requestDto.getNewPassword()
        );
        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
    }
}
