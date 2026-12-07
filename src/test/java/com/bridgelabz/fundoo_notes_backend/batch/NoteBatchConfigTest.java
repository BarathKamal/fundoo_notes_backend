package com.bridgelabz.fundoo_notes_backend.batch;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.entity.User;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import com.bridgelabz.fundoo_notes_backend.repository.UserRepository;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.database.JdbcPagingItemReader;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration tests for the UC18 JDBC-backed note batch job.
 * Creates and cleans up only its own test Note and User records.
 */

// UC18: Spring Batch JUnit Testing
@SpringBootTest(properties = {
        "spring.batch.job.enabled=false",
        "spring.jms.listener.auto-startup=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false"
})
@SpringBatchTest
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class NoteBatchConfigTest {

    @Autowired
    private JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    @Qualifier("noteProcessingJob")
    private Job noteProcessingJob;

    @Autowired
    private JobOperator jobOperator;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JdbcPagingItemReader<com.bridgelabz.fundoo_notes_backend.entity.Note> noteItemReader;

    @Autowired
    private org.springframework.batch.infrastructure.item.ItemProcessor<com.bridgelabz.fundoo_notes_backend.entity.Note,
            com.bridgelabz.fundoo_notes_backend.entity.Note> noteItemProcessor;

    @Autowired
    private org.springframework.batch.infrastructure.item.ItemWriter<com.bridgelabz.fundoo_notes_backend.entity.Note> noteItemWriter;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final List<Long> createdNoteIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();
    private final List<JobExecution> createdExecutions = new ArrayList<>();

    // Confirms the main batch configuration exposes the expected job metadata.
    @Test
    void batchConfigurationDeclaresCoreMetadata() {
        assertAll(
                () -> assertNotNull(NoteBatchConfig.class.getAnnotation(Configuration.class)),
                () -> assertNotNull(NoteBatchConfig.class.getAnnotation(EnableBatchProcessing.class)),
                () -> assertEquals("noteProcessingJob", NoteBatchConfig.JOB_NAME)
        );
    }

    // Initializes the Spring Batch test utility with the configured note job.
    @BeforeEach
    void setUp() {
        jobOperatorTestUtils.setJob(noteProcessingJob);
        jobOperatorTestUtils.setJobRepository(jobRepository);
        jobOperatorTestUtils.setJobOperator(jobOperator);
    }

    // Cleans up only test users, notes, and batch executions created by this test class.
    @AfterEach
    void cleanUpTestRecords() {
        createdNoteIds.forEach(id -> {
            if (noteRepository.existsById(id)) {
                noteRepository.deleteById(id);
            }
        });
        createdUserIds.forEach(id -> {
            if (userRepository.existsById(id)) {
                userRepository.deleteById(id);
            }
        });
        for (JobExecution execution : createdExecutions) {
            if (execution != null) {
                jobRepository.deleteJobExecution(execution);
                jobRepository.deleteJobInstance(execution.getJobInstance());
            }
        }
    }

    // Launches the note job and verifies that it completes with JDBC metadata.
    @Test
    void launchJobCompletesSuccessfullyAndPersistsMetadata() throws Exception {
        Note testNote = createTestNote();

        JobParameters parameters = jobOperatorTestUtils.getUniqueJobParametersBuilder()
                .addString("testName", "job-completion-test")
                .toJobParameters();

        JobExecution execution = jobOperatorTestUtils.startJob(parameters);
        createdExecutions.add(execution);

        assertEquals(BatchStatus.COMPLETED, execution.getStatus());

        Integer instanceCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM BATCH_JOB_INSTANCE i "
                        + "JOIN BATCH_JOB_EXECUTION e ON i.JOB_INSTANCE_ID = e.JOB_INSTANCE_ID "
                        + "WHERE e.JOB_EXECUTION_ID = ?",
                Integer.class,
                execution.getId()
        );
        assertEquals(1, instanceCount);

        Integer stepCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM BATCH_STEP_EXECUTION WHERE JOB_EXECUTION_ID = ?",
                Integer.class,
                execution.getId()
        );
        assertEquals(1, stepCount);

        assertNotNull(testNote.getId());
    }

    // Reads and processes valid and invalid notes without changing database records.
    @Test
    void readerAndProcessorHandleNotesCorrectly() throws Exception {
        Note testNote = createTestNote();

        noteItemReader.open(new ExecutionContext());
        Note readerResult = null;
        try {
            Note note;
            while ((note = noteItemReader.read()) != null) {
                if (testNote.getId().equals(note.getId())) {
                    readerResult = note;
                    break;
                }
            }
        } finally {
            noteItemReader.close();
        }

        assertNotNull(readerResult);
        assertEquals(testNote.getTitle(), readerResult.getTitle());

        Note valid = new Note();
        valid.setId(testNote.getId());
        valid.setTitle("Valid batch title");
        assertEquals(valid.getId(), noteItemProcessor.process(valid).getId());

        Note invalid = new Note();
        invalid.setId(testNote.getId());
        invalid.setTitle("   ");
        assertEquals(null, noteItemProcessor.process(invalid));
    }

    // Sends a processed note to the configured writer and verifies log output.
    @Test
    void writerLogsProcessedNote(CapturedOutput output) throws Exception {
        Note testNote = createTestNote();

        noteItemWriter.write(org.springframework.batch.infrastructure.item.Chunk.of(testNote));

        assertTrue(output.getOut().contains("Batch processed note ID " + testNote.getId()));
    }

    // Verifies identical completed parameters do not rerun and unique parameters do.
    @Test
    void completedJobRequiresNewIdentifyingParameters() throws Exception {
        JobParameters parameters = jobOperatorTestUtils.getUniqueJobParametersBuilder()
                .addString("testName", "duplicate-parameter-test")
                .toJobParameters();

        JobExecution first = jobOperatorTestUtils.startJob(parameters);
        createdExecutions.add(first);
        assertEquals(BatchStatus.COMPLETED, first.getStatus());

        assertThrows(Exception.class,
                () -> jobOperatorTestUtils.startJob(parameters));

        JobParameters uniqueParameters = jobOperatorTestUtils.getUniqueJobParametersBuilder()
                .addString("testName", "unique-parameter-test")
                .toJobParameters();
        JobExecution second = jobOperatorTestUtils.startJob(uniqueParameters);
        createdExecutions.add(second);
        assertEquals(BatchStatus.COMPLETED, second.getStatus());
    }

    // Verifies the service rejects a second start while a launch is active.
    @Test
    void serviceBlocksDuplicateConcurrentExecution() throws Exception {
        JobOperator mockJobOperator = mock(JobOperator.class);
        Job mockJob = mock(Job.class);
        JobRepository mockJobRepository = mock(JobRepository.class);
        TokenUtil mockTokenUtil = mock(TokenUtil.class);

        CountDownLatch releaseFirstLaunch = new CountDownLatch(1);
        CountDownLatch firstLaunchStarted = new CountDownLatch(1);
        when(mockTokenUtil.extractUserId("Bearer test-token")).thenReturn(1L);

        when(mockJobOperator.start(
                org.mockito.ArgumentMatchers.any(Job.class),
                org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> {
            firstLaunchStarted.countDown();
            releaseFirstLaunch.await();
            JobExecution execution = mock(JobExecution.class);
            when(execution.getId()).thenReturn(1L);
            when(execution.getStatus()).thenReturn(BatchStatus.COMPLETED);
            return execution;
        });

        NoteBatchService batchService = new NoteBatchService(
                mockJobOperator,
                mockJob,
                mockJobRepository,
                mockTokenUtil
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<?> first = executor.submit(() ->
                batchService.start("Bearer test-token")
        );
        firstLaunchStarted.await();

        org.springframework.web.server.ResponseStatusException conflict =
                assertThrows(org.springframework.web.server.ResponseStatusException.class,
                        () -> batchService.start("Bearer test-token"));
        assertEquals(409, conflict.getStatusCode().value());

        releaseFirstLaunch.countDown();
        first.get();
        executor.shutdown();
    }

    // Creates only a test user and note, recording both IDs for cleanup.
    private Note createTestNote() {
        User user = new User();
        user.setFirstName("BatchTest");
        user.setEmail("batch-test-" + System.nanoTime() + "@example.com");
        user.setPassword("not-used");
        User savedUser = userRepository.save(user);
        createdUserIds.add(savedUser.getId());

        Note note = new Note();
        note.setTitle("UC18 batch test " + System.nanoTime());
        note.setDescription("isolated test note");
        note.setPinned(false);
        note.setArchived(false);
        note.setTrashed(false);
        note.setUser(savedUser);

        Note savedNote = noteRepository.save(note);
        createdNoteIds.add(savedNote.getId());
        return savedNote;
    }
}
