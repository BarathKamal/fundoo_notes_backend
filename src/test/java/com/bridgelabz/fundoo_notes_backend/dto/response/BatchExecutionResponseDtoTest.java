package com.bridgelabz.fundoo_notes_backend.dto.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests batch execution response construction and field accessors.
 * Verifies the execution identifier and status are represented correctly.
 */
class BatchExecutionResponseDtoTest {
    // Confirms the no-argument constructor creates an empty response.
    @Test void noArgumentConstructorCreatesDto() { assertNotNull(new BatchExecutionResponseDto()); }
    // Confirms the all-arguments constructor stores execution details.
    @Test void allArgumentsConstructorStoresFields() { var dto = new BatchExecutionResponseDto(8L, "COMPLETED"); assertAll(() -> assertEquals(8L, dto.getExecutionId()), () -> assertEquals("COMPLETED", dto.getStatus())); }
    // Confirms the execution ID accessor preserves its value.
    @Test void executionIdAccessorRoundTripsValue() { var dto = new BatchExecutionResponseDto(); dto.setExecutionId(8L); assertEquals(8L, dto.getExecutionId()); }
    // Confirms the status accessor preserves its value.
    @Test void statusAccessorRoundTripsValue() { var dto = new BatchExecutionResponseDto(); dto.setStatus("FAILED"); assertEquals("FAILED", dto.getStatus()); }
    // Confirms an uninitialized response starts with no execution ID.
    @Test void emptyDtoHasNoExecutionId() { assertNull(new BatchExecutionResponseDto().getExecutionId()); }
}
