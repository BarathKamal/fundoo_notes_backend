package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Controls Excel note imports using the existing JDBC-backed Spring Batch infrastructure.
 * Validates JWT identity, launches the import job, and exposes execution status.
 */

// UC19: Excel Integration
@Service
public class NoteExcelImportService {

    private final JobOperator jobOperator;
    private final Job noteExcelImportJob;
    private final JobRepository jobRepository;
    private final TokenUtil tokenUtil;

    // Injects batch launch, metadata repository, and JWT validation dependencies.
    public NoteExcelImportService(JobOperator jobOperator,
                                  Job noteExcelImportJob,
                                  JobRepository jobRepository,
                                  TokenUtil tokenUtil) {
        this.jobOperator = jobOperator;
        this.noteExcelImportJob = noteExcelImportJob;
        this.jobRepository = jobRepository;
        this.tokenUtil = tokenUtil;
    }

    // Validates and launches an uploaded Excel import job.
    public BatchExecutionResponseDto importNotes(MultipartFile file,
                                                 String authorizationHeader) throws IOException {
        tokenUtil.extractUserId(authorizationHeader);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Excel file is required");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Upload must be an .xlsx Excel file");
        }

        Path tempFile = Files.createTempFile("fundoo-note-import-", ".xlsx");
        file.transferTo(tempFile);

        try {
            JobParameters parameters = new JobParametersBuilder()
                    .addString("excelFilePath", tempFile.toAbsolutePath().toString())
                    .addLong("importedAt", System.currentTimeMillis())
                    .toJobParameters();
            JobExecution execution = jobOperator.start(noteExcelImportJob, parameters);
            return new BatchExecutionResponseDto(
                    execution.getId(),
                    execution.getStatus().name()
            );
        } catch (org.springframework.batch.core.launch.JobExecutionAlreadyRunningException
                 | org.springframework.batch.core.launch.JobRestartException
                 | org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException
                 | org.springframework.batch.core.job.parameters.InvalidJobParametersException exception) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Excel import batch job could not be started",
                    exception
            );
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Validates bearer authentication and retrieves import execution status.
    public BatchExecutionResponseDto getStatus(Long executionId,
                                               String authorizationHeader) {
        tokenUtil.extractUserId(authorizationHeader);
        JobExecution execution = jobRepository.getJobExecution(executionId);
        if (execution == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Batch execution not found"
            );
        }
        return new BatchExecutionResponseDto(
                execution.getId(),
                execution.getStatus().name()
        );
    }
}
