package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetConfirmDto;
import com.bridgelabz.fundoo_notes_backend.dto.request.PasswordResetRequestDto;
import com.bridgelabz.fundoo_notes_backend.service.PasswordResetService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Verifies password reset endpoint responses remain successful JSON messages.
 * The service is mocked so no database, Redis, or SMTP server is required.
 */

// UC23: SMTP and Mailpit Integration
class PasswordResetControllerTest {

    // Verifies a reset request returns the existing message as a JSON object.
    @Test
    void requestResetReturnsJsonMessage() {
        PasswordResetService passwordResetService = mock(PasswordResetService.class);
        PasswordResetController controller = new PasswordResetController(passwordResetService);

        var response = controller.requestReset(new PasswordResetRequestDto("user@example.com"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("message", "Password reset OTP requested"), response.getBody());
        verify(passwordResetService).requestReset("user@example.com");
    }

    // Verifies a reset confirmation returns the existing success message as a JSON object.
    @Test
    void confirmResetReturnsJsonMessage() {
        PasswordResetService passwordResetService = mock(PasswordResetService.class);
        PasswordResetController controller = new PasswordResetController(passwordResetService);

        var response = controller.confirmReset(
                new PasswordResetConfirmDto("user@example.com", "123456", "new-password"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("message", "Password reset successful"), response.getBody());
        verify(passwordResetService).resetPassword("user@example.com", "123456", "new-password");
    }

    // Confirms both password reset endpoints share the expected route prefix.
    @Test void declaresPasswordResetBaseRoute() { assertEquals("/api/users/password-reset",PasswordResetController.class.getAnnotation(RequestMapping.class).value()[0]); }

    // Confirms the request operation is mapped to its request route.
    @Test void declaresRequestRoute() throws Exception { assertEquals("/request",PasswordResetController.class.getMethod("requestReset",PasswordResetRequestDto.class).getAnnotation(PostMapping.class).value()[0]); }

    // Confirms the confirmation operation is mapped to its confirm route.
    @Test void declaresConfirmRoute() throws Exception { assertEquals("/confirm",PasswordResetController.class.getMethod("confirmReset",PasswordResetConfirmDto.class).getAnnotation(PostMapping.class).value()[0]); }
}
