package com.bridgelabz.fundoo_notes_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents Spring Batch execution identification and status.
 * Contains no internal batch context or sensitive data.
 */

// UC18: Spring Batch Integration
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchExecutionResponseDto {

    private Long executionId;
    private String status;
}
