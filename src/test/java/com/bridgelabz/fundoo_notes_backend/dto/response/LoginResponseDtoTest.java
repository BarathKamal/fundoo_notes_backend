package com.bridgelabz.fundoo_notes_backend.dto.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests login response DTO construction and token/message accessors.
 * Ensures authentication results are carried correctly to API clients.
 */
class LoginResponseDtoTest {
    // Confirms the no-argument constructor initializes an empty response.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new LoginResponseDto()); }
    // Confirms the all-arguments constructor assigns both response values.
    @Test void allArgumentsConstructorAssignsFields() { var dto = new LoginResponseDto("jwt-value", "Login successful"); assertAll(() -> assertEquals("jwt-value", dto.getToken()), () -> assertEquals("Login successful", dto.getMessage())); }
    // Confirms the token accessor preserves its value.
    @Test void tokenAccessorRoundTripsValue() { var dto = new LoginResponseDto(); dto.setToken("jwt-value"); assertEquals("jwt-value", dto.getToken()); }
    // Confirms the message accessor preserves its value.
    @Test void messageAccessorRoundTripsValue() { var dto = new LoginResponseDto(); dto.setMessage("Login successful"); assertEquals("Login successful", dto.getMessage()); }
    // Confirms token values remain independent from messages.
    @Test void tokenAndMessageRemainDistinct() { var dto = new LoginResponseDto("jwt-value", "Login successful"); assertNotEquals(dto.getToken(), dto.getMessage()); }
}
