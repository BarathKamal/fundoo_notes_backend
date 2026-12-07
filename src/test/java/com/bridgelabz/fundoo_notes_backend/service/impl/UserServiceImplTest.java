package com.bridgelabz.fundoo_notes_backend.service.impl;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests user registration and login behavior with a mocked repository.
 * Covers successful lookups, persistence, and missing or duplicate users.
 */
class UserServiceImplTest {
    private UserRepository repository;
    private UserServiceImpl service;

    // Creates the service with an isolated repository mock for each test.
    @BeforeEach void setUp() { repository = mock(UserRepository.class); service = new UserServiceImpl(repository); }
    // Confirms registration persists and returns the created user's safe fields.
    @Test void registerSavesUserAndReturnsResponse() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(repository.findByEmail(request.getEmail())).thenReturn(Optional.empty()); when(repository.save(any(User.class))).thenAnswer(invocation -> { User saved = invocation.getArgument(0); saved.setId(4L); return saved; }); var response = service.register(request); assertAll(() -> assertEquals(4L, response.getId()), () -> assertEquals("Asha", response.getFirstName()), () -> assertEquals("asha@example.com", response.getEmail())); }
    // Confirms registration stores the requested password on the entity.
    @Test void registerPersistsPassword() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(repository.findByEmail(request.getEmail())).thenReturn(Optional.empty()); when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0)); service.register(request); verify(repository).save(argThat(user -> "secret".equals(user.getPassword()))); }
    // Confirms registration rejects an email already in use.
    @Test void registerRejectsDuplicateEmail() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(repository.findByEmail(request.getEmail())).thenReturn(Optional.of(new User())); assertThrows(IllegalArgumentException.class, () -> service.register(request)); verify(repository, never()).save(any()); }
    // Confirms login returns the pending-authentication response for a found user.
    @Test void loginReturnsResponseForExistingUser() { when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(new User())); var response = service.login(new LoginRequestDto("asha@example.com", "secret")); assertAll(() -> assertNull(response.getToken()), () -> assertTrue(response.getMessage().contains("authentication pending"))); }
    // Confirms login rejects an email with no matching user.
    @Test void loginRejectsUnknownEmail() { when(repository.findByEmail("missing@example.com")).thenReturn(Optional.empty()); assertThrows(IllegalArgumentException.class, () -> service.login(new LoginRequestDto("missing@example.com", "secret"))); }
    // Confirms login searches using the supplied email.
    @Test void loginLooksUpRequestedEmail() { when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(new User())); service.login(new LoginRequestDto("asha@example.com", "secret")); verify(repository).findByEmail("asha@example.com"); }
}
