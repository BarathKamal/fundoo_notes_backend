package com.bridgelabz.fundoo_notes_backend.service;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the user service interface contract for registration and login.
 * Ensures both operations expose the expected request and response types.
 */
class UserServiceTest {
    // Confirms the service declares registration.
    @Test void declaresRegisterOperation() { assertDoesNotThrow(() -> UserService.class.getMethod("register", UserRegisterRequestDto.class)); }
    // Confirms registration returns safe user details.
    @Test void registerReturnsUserResponse() throws NoSuchMethodException { assertEquals(com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto.class, registerMethod().getReturnType()); }
    // Confirms the service declares login.
    @Test void declaresLoginOperation() { assertDoesNotThrow(() -> UserService.class.getMethod("login", LoginRequestDto.class)); }
    // Confirms login returns an authentication response.
    @Test void loginReturnsLoginResponse() throws NoSuchMethodException { assertEquals(com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto.class, UserService.class.getMethod("login", LoginRequestDto.class).getReturnType()); }
    // Confirms registration accepts the registration request DTO.
    @Test void registerAcceptsRegistrationRequest() throws NoSuchMethodException { assertEquals(UserRegisterRequestDto.class, registerMethod().getParameterTypes()[0]); }
    // Confirms the service exposes token invalidation for logout.
    @Test void declaresLogoutOperation() { assertDoesNotThrow(() -> UserService.class.getMethod("logout", String.class)); }
    // Locates the service registration method.
    private Method registerMethod() throws NoSuchMethodException { return UserService.class.getMethod("register", UserRegisterRequestDto.class); }
}
