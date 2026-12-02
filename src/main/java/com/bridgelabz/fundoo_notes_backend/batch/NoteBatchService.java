package com.bridgelabz.fundoo_notes_backend.batch;

import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controls note batch job execution and exposes execution status.
 * Protects against duplicate simultaneous launches and validates JWT identity.
 */

// UC19: Excel Integration
// UC18: Spring Batch Integration
@Service
public class NoteBatchService {

    private final JobOperator jobOperator;
    private final Job noteProcessingJob;
    private final JobRepository jobRepository;
    private final TokenUtil tokenUtil;
    private final AtomicBoolean running = new AtomicBoolean(false);

    // Injects job launching, repository, and JWT dependencies.
    public NoteBatchService(JobOperator jobOperator,
                            Job noteProcessingJob,
                            JobRepository jobRepository,
                            TokenUtil tokenUtil) {
        this.jobOperator = jobOperator;
        this.noteProcessingJob = noteProcessingJob;
        this.jobRepository = jobRepository;
        this.tokenUtil = tokenUtil;
    }

    // Launches the note batch once and returns its execution identifier and status.
    public BatchExecutionResponseDto start(String authorizationHeader) {
        tokenUtil.extractUserId(authorizationHeader);

        if (!running.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Note batch job is already running");
        }

        try {
            JobParameters parameters = new JobParametersBuilder()
                    .addLong("triggeredAt", System.currentTimeMillis())
                    .toJobParameters();
            JobExecution execution = jobOperator.start(noteProcessingJob, parameters);
            return new BatchExecutionResponseDto(
                    execution.getId(),
                    execution.getStatus().name()
            );
        } catch (org.springframework.batch.core.launch.JobExecutionAlreadyRunningException
                 | org.springframework.batch.core.launch.JobRestartException
                 | org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException
                 | org.springframework.batch.core.job.parameters.InvalidJobParametersException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Note batch job could not be started", exception);
        } finally {
            running.set(false);
        }
    }

    // Validates bearer authentication before querying batch execution status.
    public void startStatusAuthorization(String authorizationHeader) {
        tokenUtil.extractUserId(authorizationHeader);
    }

    // Retrieves batch execution status from Spring Batch metadata.
    public BatchExecutionResponseDto getStatus(Long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Batch execution not found");
        }
        return new BatchExecutionResponseDto(
                execution.getId(),
                execution.getStatus().name()
        );
    }
}
