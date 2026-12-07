package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.exception.EmailDeliveryException;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.EmailService;
import com.bridgelabz.fundoo_notes_backend.service.PasswordResetService;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Implements Redis-backed password-reset OTP generation and verification.
 * OTP values are never logged or included in API responses.
 */

// UC17: Token and OTP Caching
@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenAndOtpCacheService tokenAndOtpCacheService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    // UC23: SMTP and Mailpit Integration
    // Injects persistence, password encoding, OTP cache, and email delivery dependencies.
    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordEncoder passwordEncoder,
                                    TokenAndOtpCacheService tokenAndOtpCacheService,
                                    EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenAndOtpCacheService = tokenAndOtpCacheService;
        this.emailService = emailService;
    }

    // Generates and caches a six-digit OTP for an existing user email.
    @Override
    public void requestReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        int otpNumber = secureRandom.nextInt(900000) + 100000;
        String otp = String.valueOf(otpNumber);
        tokenAndOtpCacheService.storeOtp(email, otp);
        try {
            emailService.sendPasswordResetOtp(email, otp);
        } catch (EmailDeliveryException exception) {
            tokenAndOtpCacheService.deleteOtp(email);
            throw exception;
        }
        log.info("Password-reset OTP requested for user ID {}", user.getId());
    }

    // Validates the cached OTP and replaces the encoded password on success.
    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        if (!tokenAndOtpCacheService.validateOtp(email, otp)) {
            throw new InvalidCredentialsException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenAndOtpCacheService.deleteOtp(email);
        log.info("Password reset successfully completed for user ID {}", user.getId());
    }
}
