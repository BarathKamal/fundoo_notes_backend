package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.messaging.UserRegistrationProducer;
import com.bridgelabz.fundoo_notes_backend.exception.InvalidCredentialsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserAlreadyExistsException;
import com.bridgelabz.fundoo_notes_backend.exception.UserNotFoundException;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.service.TokenAndOtpCacheService;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests registration and authentication using mocked collaborators.
 * Covers encoded password persistence and JWT generation for valid logins.
 */
class UserServiceImplTest {
    private UserRepository repository;
    private PasswordEncoder encoder;
    private TokenUtil tokenUtil;
    private UserRegistrationProducer registrationProducer;
    private TokenAndOtpCacheService tokenCache;
    private UserServiceImpl service;
    // Creates an isolated service with repository, encoder, and token mocks.
    @BeforeEach void setUp() { repository = mock(UserRepository.class); encoder = mock(PasswordEncoder.class); tokenUtil = mock(TokenUtil.class); registrationProducer = mock(UserRegistrationProducer.class); tokenCache = mock(TokenAndOtpCacheService.class); service = new UserServiceImpl(repository, encoder, tokenUtil, registrationProducer, tokenCache); }
    // Confirms registration stores the encoded password and returns safe fields.
    @Test void registerEncodesPasswordAndReturnsResponse() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(repository.findByEmail(request.getEmail())).thenReturn(Optional.empty()); when(encoder.encode("secret")).thenReturn("encoded"); when(repository.save(any(User.class))).thenAnswer(invocation -> { User saved = invocation.getArgument(0); saved.setId(4L); return saved; }); var response = service.register(request); assertAll(() -> assertEquals(4L, response.getId()), () -> assertEquals("Asha", response.getFirstName()), () -> assertEquals("asha@example.com", response.getEmail())); verify(repository).save(argThat(user -> "encoded".equals(user.getPassword()))); verify(registrationProducer).publishRegistration(argThat(event -> "asha@example.com".equals(event.getEmail()))); }
    // Confirms registration rejects an email that already exists.
    @Test void registerRejectsDuplicateEmail() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(repository.findByEmail(request.getEmail())).thenReturn(Optional.of(new User())); assertThrows(UserAlreadyExistsException.class, () -> service.register(request)); verify(repository, never()).save(any()); verifyNoInteractions(registrationProducer); }
    // Confirms login with valid credentials returns a generated token.
    @Test void loginReturnsGeneratedTokenForValidCredentials() { User user = new User(); user.setId(4L); user.setPassword("encoded"); when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(user)); when(encoder.matches("secret", "encoded")).thenReturn(true); when(tokenUtil.generateToken(4L)).thenReturn("jwt-token"); when(tokenUtil.getRemainingValidityMillis("Bearer jwt-token")).thenReturn(60_000L); var response = service.login(new LoginRequestDto("asha@example.com", "secret")); assertAll(() -> assertEquals("jwt-token", response.getToken()), () -> assertEquals("Login successful", response.getMessage())); verify(tokenCache).storeTokenMetadata("jwt-token", 4L, Duration.ofMillis(60_000L)); }
    // Confirms login rejects an unknown email.
    @Test void loginRejectsUnknownEmail() { when(repository.findByEmail("missing@example.com")).thenReturn(Optional.empty()); assertThrows(UserNotFoundException.class, () -> service.login(new LoginRequestDto("missing@example.com", "secret"))); }
    // Confirms login rejects a password that does not match the stored hash.
    @Test void loginRejectsIncorrectPassword() { User user = new User(); user.setPassword("encoded"); when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(user)); when(encoder.matches("wrong", "encoded")).thenReturn(false); assertThrows(InvalidCredentialsException.class, () -> service.login(new LoginRequestDto("asha@example.com", "wrong"))); }
    // Confirms token generation receives the matched user's ID.
    @Test void loginGeneratesTokenForMatchedUserId() { User user = new User(); user.setId(4L); user.setPassword("encoded"); when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(user)); when(encoder.matches("secret", "encoded")).thenReturn(true); when(tokenUtil.generateToken(4L)).thenReturn("jwt-token"); service.login(new LoginRequestDto("asha@example.com", "secret")); verify(tokenUtil).generateToken(4L); }
}
