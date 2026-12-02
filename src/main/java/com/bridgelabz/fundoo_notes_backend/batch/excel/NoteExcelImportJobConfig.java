package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.IOException;

/**
 * Configures the UC19 Excel note import Spring Batch job and chunk step.
 * Uses the existing JDBC JobRepository and isolates import processing from CRUD services.
 */

// UC19: Excel Integration
@Configuration
public class NoteExcelImportJobConfig {

    public static final String JOB_NAME = "noteExcelImportJob";

    // Creates a step-scoped POI reader from the uploaded file job parameter.
    @Bean
    @StepScope
    public NoteExcelReader noteExcelReader(
            @Value("#{jobParameters['excelFilePath']}") String excelFilePath) throws IOException {
        return new NoteExcelReader(excelFilePath);
    }

    // Creates the processor using the existing user repository.
    @Bean
    public ItemProcessor<com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow,
            NoteExcelImportResult> noteExcelProcessor(UserRepository userRepository) {
        return new NoteExcelProcessor(userRepository);
    }

    // Creates the writer using the existing note repository.
    @Bean
    public ItemWriter<NoteExcelImportResult> noteExcelWriter(NoteRepository noteRepository) {
        return new NoteExcelWriter(noteRepository);
    }

    // Creates the chunk-oriented Excel import step.
    @Bean
    public Step noteExcelImportStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   NoteExcelReader noteExcelReader,
                                   ItemProcessor<com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow,
                                           NoteExcelImportResult> noteExcelProcessor,
                                   ItemWriter<NoteExcelImportResult> noteExcelWriter) {
        return new ChunkOrientedStepBuilder<
                        com.bridgelabz.fundoo_notes_backend.dto.request.NoteExcelRow,
                        NoteExcelImportResult>("noteExcelImportStep", jobRepository, 10)
                .transactionManager(transactionManager)
                .reader(noteExcelReader)
                .processor(noteExcelProcessor)
                .writer(noteExcelWriter)
                .build();
    }

    // Creates the Excel import job using the existing JDBC JobRepository.
    @Bean
    public Job noteExcelImportJob(JobRepository jobRepository, Step noteExcelImportStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(noteExcelImportStep)
                .build();
    }
}
