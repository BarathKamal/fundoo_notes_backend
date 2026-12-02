package com.bridgelabz.fundoo_notes_backend.batch;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.Order;
import org.springframework.batch.infrastructure.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcPagingItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.batch.infrastructure.item.database.support.DataFieldMaxValueIncrementerFactory;
import org.springframework.batch.infrastructure.item.database.support.DefaultDataFieldMaxValueIncrementerFactory;

import javax.sql.DataSource;
import java.util.Map;

/**
 * Configures the UC18 note-processing Spring Batch job and chunk step.
 * Reads notes from MySQL, validates them, and logs processed note identifiers.
 */

// UC19: Excel Integration
// UC18: Spring Batch Integration
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository(databaseType = "${spring.batch.jdbc.database-type:MYSQL}", dataSourceRef = "dataSource", transactionManagerRef = "transactionManager", incrementerFactoryRef = "batchIncrementerFactory")
public class NoteBatchConfig {

    public static final String JOB_NAME = "noteProcessingJob";

    // Creates a database-aware sequence incrementer factory for Batch metadata tables.
    @Bean
    public DataFieldMaxValueIncrementerFactory batchIncrementerFactory(DataSource dataSource) {
        return new DefaultDataFieldMaxValueIncrementerFactory(dataSource);
    }

    // Creates a JDBC paging reader that reads notes ordered by ID.
    @Bean
    public JdbcPagingItemReader<Note> noteItemReader(DataSource dataSource) throws Exception {
        return new JdbcPagingItemReaderBuilder<Note>()
                .name("noteItemReader")
                .dataSource(dataSource)
                .selectClause("n.id, n.title, n.description, n.pinned, n.archived, n.trashed")
                .fromClause("notes n")
                .sortKeys(Map.of("id", Order.ASCENDING))
                .pageSize(10)
                .rowMapper((resultSet, rowNumber) -> {
                    Note note = new Note();
                    note.setId(resultSet.getLong("id"));
                    note.setTitle(resultSet.getString("title"));
                    note.setDescription(resultSet.getString("description"));
                    note.setPinned(resultSet.getBoolean("pinned"));
                    note.setArchived(resultSet.getBoolean("archived"));
                    note.setTrashed(resultSet.getBoolean("trashed"));
                    return note;
                })
                .build();
    }

    // Processes notes without changing title or state fields persisted in MySQL.
    @Bean
    public ItemProcessor<Note, Note> noteItemProcessor() {
        return note -> note.getId() != null
                && note.getTitle() != null
                && !note.getTitle().isBlank()
                ? note
                : null;
    }

    // Writes processed note identifiers to application logs without changing business data.
    @Bean
    public ItemWriter<Note> noteItemWriter() {
        return chunk -> chunk.getItems().forEach(note ->
                org.slf4j.LoggerFactory
                        .getLogger(NoteBatchConfig.class)
                        .info("Batch processed note ID {}", note.getId())
        );
    }

    // Creates the chunk-oriented note-processing step.
    @Bean
    public Step noteProcessingStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   @Qualifier("noteItemReader") JdbcPagingItemReader<Note> reader,
                                   @Qualifier("noteItemProcessor") ItemProcessor<Note, Note> processor,
                                   @Qualifier("noteItemWriter") ItemWriter<Note> writer) {
        return new ChunkOrientedStepBuilder<Note, Note>(
                        "processNotesStep", jobRepository, 10)
                .transactionManager(transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    // Creates the note-processing batch job.
    @Bean
    public Job noteProcessingJob(JobRepository jobRepository,
                                 @Qualifier("noteProcessingStep") Step step) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(step)
                .build();
    }
}
