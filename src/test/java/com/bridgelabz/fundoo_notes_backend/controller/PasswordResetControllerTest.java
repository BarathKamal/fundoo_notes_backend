package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetConfirmDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetRequestDto;
import com.bridgelabz.fundoo_notes_backend.service.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests password-reset controller routes, responses, and service delegation.
 * Confirms request and confirmation endpoints do not expose OTP values.
 */
class PasswordResetControllerTest {
    private PasswordResetService service;
    private PasswordResetController controller;
    // Creates the controller with a mocked password-reset service.
    @BeforeEach void setUp() { service = mock(PasswordResetService.class); controller = new PasswordResetController(service); }
    // Confirms the controller uses the password-reset base route.
    @Test void controllerHasPasswordResetBasePath() { assertEquals("/api/users/password-reset", PasswordResetController.class.getAnnotation(RequestMapping.class).value()[0]); }
    // Confirms OTP request returns a success message without exposing a code.
    @Test void requestResetReturnsSafeSuccess() { var response = controller.requestReset(new PasswordResetRequestDto("asha@example.com")); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertEquals("Password reset OTP requested", response.getBody()), () -> assertFalse(response.getBody().matches(".*\\d{6}.*"))); verify(service).requestReset("asha@example.com"); }
    // Confirms reset confirmation returns a success message.
    @Test void confirmResetReturnsSuccess() { var response = controller.confirmReset(new PasswordResetConfirmDto("asha@example.com", "123456", "new-secret")); assertAll(() -> assertEquals(HttpStatus.OK, response.getStatusCode()), () -> assertEquals("Password reset successful", response.getBody())); verify(service).resetPassword("asha@example.com", "123456", "new-secret"); }
    // Confirms request route maps to the request path.
    @Test void requestMethodHasExpectedRoute() throws NoSuchMethodException { assertEquals("/request", PasswordResetController.class.getMethod("requestReset", PasswordResetRequestDto.class).getAnnotation(PostMapping.class).value()[0]); }
    // Confirms confirmation route maps to the confirm path.
    @Test void confirmMethodHasExpectedRoute() throws NoSuchMethodException { assertEquals("/confirm", PasswordResetController.class.getMethod("confirmReset", PasswordResetConfirmDto.class).getAnnotation(PostMapping.class).value()[0]); }
}
