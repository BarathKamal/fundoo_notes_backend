package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests password-reset OTP generation, verification, and password replacement.
 * Ensures codes are cached, passwords encoded, and invalid requests rejected.
 */
class PasswordResetServiceImplTest {
    private UserRepository users;
    private PasswordEncoder encoder;
    private TokenAndOtpCacheService cache;
    private PasswordResetServiceImpl service;
    // Creates the reset service with mocked persistence, encoding, and cache.
    @BeforeEach void setUp() { users = mock(UserRepository.class); encoder = mock(PasswordEncoder.class); cache = mock(TokenAndOtpCacheService.class); service = new PasswordResetServiceImpl(users, encoder, cache); }
    // Confirms reset requests cache a six-digit OTP for an existing email.
    @Test void requestResetStoresSixDigitOtp() { User user = new User(); user.setId(7L); when(users.findByEmail("asha@example.com")).thenReturn(Optional.of(user)); service.requestReset("asha@example.com"); verify(cache).storeOtp(eq("asha@example.com"), argThat(otp -> otp.matches("\\d{6}"))); }
    // Confirms reset requests reject emails not linked to an account.
    @Test void requestResetRejectsUnknownEmail() { when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.requestReset("missing@example.com")); verifyNoInteractions(cache); }
    // Confirms valid OTPs replace the password with an encoded value and are deleted.
    @Test void resetPasswordEncodesAndStoresNewPassword() { User user = new User(); user.setId(7L); when(cache.validateOtp("asha@example.com", "123456")).thenReturn(true); when(users.findByEmail("asha@example.com")).thenReturn(Optional.of(user)); when(encoder.encode("new-secret")).thenReturn("encoded-secret"); service.resetPassword("asha@example.com", "123456", "new-secret"); assertEquals("encoded-secret", user.getPassword()); verify(users).save(user); verify(cache).deleteOtp("asha@example.com"); }
    // Confirms an invalid OTP prevents password changes and user lookup.
    @Test void resetPasswordRejectsInvalidOtp() { when(cache.validateOtp("asha@example.com", "wrong")).thenReturn(false); assertThrows(InvalidCredentialsException.class, () -> service.resetPassword("asha@example.com", "wrong", "new-secret")); verifyNoInteractions(users); verify(cache, never()).deleteOtp(anyString()); }
    // Confirms a valid OTP still requires the user record to exist.
    @Test void resetPasswordRejectsMissingUser() { when(cache.validateOtp("missing@example.com", "123456")).thenReturn(true); when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.resetPassword("missing@example.com", "123456", "new-secret")); verifyNoInteractions(encoder); verify(cache, never()).deleteOtp(anyString()); }
    // Confirms successful reset validates the exact supplied OTP.
    @Test void resetPasswordValidatesOtpAgainstEmail() { when(cache.validateOtp("asha@example.com", "123456")).thenReturn(false); assertThrows(InvalidCredentialsException.class, () -> service.resetPassword("asha@example.com", "123456", "secret")); verify(cache).validateOtp("asha@example.com", "123456"); }
}
