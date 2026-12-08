package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.LoginRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.UserRegisterRequestDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.LoginResponseDto;
import com.bridgelabz.fundoo_notes_backend.dto.response.UserResponseDto;
import com.bridgelabz.fundoo_notes_backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests user controller responses and delegation to the service layer.
 * Verifies registration and login return the expected HTTP status and body.
 */
class UserControllerTest {
    private UserService service;
    private UserController controller;

    // Creates the controller with an isolated user service mock for each test.
    @BeforeEach void setUp() { service = mock(UserService.class); controller = new UserController(service); }
    // Confirms successful registration returns HTTP 201.
    @Test void registerReturnsCreatedStatus() { when(service.register(any())).thenReturn(new UserResponseDto(1L, "Asha", "asha@example.com")); assertEquals(HttpStatus.CREATED, controller.register(new UserRegisterRequestDto("Asha", "asha@example.com", "secret")).getStatusCode()); }
    // Confirms registration returns the response produced by the service.
    @Test void registerReturnsServiceBody() { var expected = new UserResponseDto(1L, "Asha", "asha@example.com"); when(service.register(any())).thenReturn(expected); assertSame(expected, controller.register(new UserRegisterRequestDto("Asha", "asha@example.com", "secret")).getBody()); }
    // Confirms registration delegates the request to the service.
    @Test void registerDelegatesRequest() { var request = new UserRegisterRequestDto("Asha", "asha@example.com", "secret"); when(service.register(request)).thenReturn(new UserResponseDto()); controller.register(request); verify(service).register(request); }
    // Confirms successful login returns HTTP 200.
    @Test void loginReturnsOkStatus() { when(service.login(any())).thenReturn(new LoginResponseDto("jwt", "ok")); assertEquals(HttpStatus.OK, controller.login(new LoginRequestDto("asha@example.com", "secret")).getStatusCode()); }
    // Confirms login returns the response produced by the service.
    @Test void loginReturnsServiceBody() { var expected = new LoginResponseDto("jwt", "ok"); when(service.login(any())).thenReturn(expected); assertSame(expected, controller.login(new LoginRequestDto("asha@example.com", "secret")).getBody()); }
    // Confirms login delegates the request to the service.
    @Test void loginDelegatesRequest() { var request = new LoginRequestDto("asha@example.com", "secret"); when(service.login(request)).thenReturn(new LoginResponseDto()); controller.login(request); verify(service).login(request); }
    // Confirms logout delegates the bearer token and returns a success message.
    @Test void logoutInvalidatesTokenAndReturnsSuccess() { var response = controller.logout("Bearer jwt"); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertEquals("Logout successful", response.getBody())); verify(service).logout("Bearer jwt"); }
}
