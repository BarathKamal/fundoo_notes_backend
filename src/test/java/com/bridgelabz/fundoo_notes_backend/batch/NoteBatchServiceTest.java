package com.bridgelabz.fundoo_notes_backend.batch;

import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests authenticated batch launch and execution status retrieval.
 * Covers job result mapping, authorization, and missing execution handling.
 */
class NoteBatchServiceTest {
    private JobOperator operator;
    private Job job;
    private JobRepository repository;
    private TokenUtil tokens;
    private NoteBatchService service;
    // Creates the batch service with mocked launch, repository, and token dependencies.
    @BeforeEach void setUp() { operator = mock(JobOperator.class); job = mock(Job.class); repository = mock(JobRepository.class); tokens = mock(TokenUtil.class); service = new NoteBatchService(operator, job, repository, tokens); }
    // Confirms the class is registered as a Spring service.
    @Test void classHasServiceAnnotation() { assertNotNull(NoteBatchService.class.getAnnotation(Service.class)); }
    // Confirms starting a job validates the token and returns execution details.
    @Test void startReturnsExecutionDetails() throws Exception { JobExecution execution = mock(JobExecution.class); when(execution.getId()).thenReturn(8L); when(execution.getStatus()).thenReturn(BatchStatus.COMPLETED); when(operator.start(eq(job), any())).thenReturn(execution); var result = service.start("Bearer jwt"); assertAll(() -> assertEquals(8L, result.getExecutionId()), () -> assertEquals("COMPLETED", result.getStatus())); verify(tokens).extractUserId("Bearer jwt"); verify(operator).start(eq(job), any()); }
    // Confirms status lookup validates authorization before returning metadata.
    @Test void statusAuthorizationValidatesToken() { service.startStatusAuthorization("Bearer jwt"); verify(tokens).extractUserId("Bearer jwt"); }
    // Confirms a known execution maps its ID and status into a response.
    @Test void getStatusReturnsExecutionDetails() { JobExecution execution = mock(JobExecution.class); when(repository.getJobExecution(8L)).thenReturn(execution); when(execution.getId()).thenReturn(8L); when(execution.getStatus()).thenReturn(BatchStatus.STARTED); var result = service.getStatus(8L); assertAll(() -> assertEquals(8L, result.getExecutionId()), () -> assertEquals("STARTED", result.getStatus())); }
    // Confirms unknown executions produce HTTP 404.
    @Test void getStatusRejectsMissingExecution() { when(repository.getJobExecution(99L)).thenReturn(null); var error = assertThrows(ResponseStatusException.class, () -> service.getStatus(99L)); assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode()); }
    // Confirms the execution repository is queried with the requested ID.
    @Test void getStatusQueriesRequestedExecutionId() { JobExecution execution = mock(JobExecution.class); when(repository.getJobExecution(8L)).thenReturn(execution); when(execution.getStatus()).thenReturn(BatchStatus.COMPLETED); service.getStatus(8L); verify(repository).getJobExecution(8L); }
}
