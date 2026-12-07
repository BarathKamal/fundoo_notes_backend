package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.EmailDeliveryException;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies password-reset OTP delivery, failure cleanup, and existing reset checks.
 * All persistence, cache, password encoding, and email dependencies are mocked.
 */

// UC23: SMTP and Mailpit Integration
@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenAndOtpCacheService tokenAndOtpCacheService;
    @Mock
    private EmailService emailService;
    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    // Verifies a six-digit OTP is cached and the same value is sent by email.
    @Test
    void requestResetStoresAndEmailsOtp() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(new User()));

        assertDoesNotThrow(() -> passwordResetService.requestReset("user@example.com"));

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(tokenAndOtpCacheService).storeOtp(eq("user@example.com"), otpCaptor.capture());
        String otp = otpCaptor.getValue();
        assertTrue(otp.matches("\\d{6}"));
        verify(emailService).sendPasswordResetOtp("user@example.com", otp);
    }

    // Verifies a failed email delivery invalidates the newly stored OTP and remains an error.
    @Test
    void requestResetDeletesOtpWhenEmailDeliveryFails() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(new User()));
        org.mockito.Mockito.doThrow(new EmailDeliveryException("Email delivery failed", new RuntimeException()))
                .when(emailService).sendPasswordResetOtp(eq("user@example.com"), any(String.class));

        assertThrows(EmailDeliveryException.class,
                () -> passwordResetService.requestReset("user@example.com"));

        verify(tokenAndOtpCacheService).deleteOtp("user@example.com");
    }

    // Rejects an invalid OTP before any password mutation.
    @Test
    void resetPasswordRejectsInvalidOtp() {
        when(tokenAndOtpCacheService.validateOtp("user@example.com", "000000")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> passwordResetService.resetPassword("user@example.com", "000000", "new-password"));

        verify(userRepository, never()).save(any(User.class));
    }

    // Rejects an expired OTP because the cache no longer validates it.
    @Test
    void resetPasswordRejectsExpiredOtp() {
        when(tokenAndOtpCacheService.validateOtp("user@example.com", "123456")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> passwordResetService.resetPassword("user@example.com", "123456", "new-password"));

        verify(userRepository, never()).save(any(User.class));
    }

    // Verifies a valid OTP preserves the existing encoded-password and cache-invalidation behavior.
    @Test
    void resetPasswordUpdatesPasswordAndDeletesOtp() {
        User user = new User();
        when(tokenAndOtpCacheService.validateOtp("user@example.com", "123456")).thenReturn(true);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-password");

        passwordResetService.resetPassword("user@example.com", "123456", "new-password");

        verify(passwordEncoder).encode("new-password");
        verify(userRepository).save(user);
        verify(tokenAndOtpCacheService).deleteOtp("user@example.com");
    }
}
