package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.repository.*;
import com.bridgelabz.fundoo_notes_backend.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests Excel import request validation and execution status behavior.
 * Uses mocked batch collaborators and token validation for isolation.
 */
class NoteExcelImportServiceTest {
    private JobOperator operator; private JobRepository repository; private TokenUtil tokens; private NoteExcelImportService service;
    // Creates the service with isolated batch and token dependencies.
    @BeforeEach void setUp() { operator=mock(JobOperator.class); repository=mock(JobRepository.class); tokens=mock(TokenUtil.class); service=new NoteExcelImportService(operator,mock(Job.class),repository,tokens); }
    // Rejects an absent upload before starting a batch job.
    @Test void rejectsMissingFile() { assertThrows(IllegalArgumentException.class,()->service.importNotes(null,"Bearer token")); verifyNoInteractions(operator); }
    // Rejects an empty upload before starting a batch job.
    @Test void rejectsEmptyFile() { var file=new MockMultipartFile("file","notes.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",new byte[0]); assertThrows(IllegalArgumentException.class,()->service.importNotes(file,"Bearer token")); }
    // Rejects uploads that do not use the XLSX extension.
    @Test void rejectsUnsupportedExtension() { var file=new MockMultipartFile("file","notes.csv","text/csv","x".getBytes()); assertThrows(IllegalArgumentException.class,()->service.importNotes(file,"Bearer token")); }
    // Checks the authorization token before evaluating a valid file.
    @Test void validatesTokenBeforeFile() { var file=new MockMultipartFile("file","notes.csv","text/csv","x".getBytes()); when(tokens.extractUserId("Bearer token")).thenReturn(1L); assertThrows(IllegalArgumentException.class,()->service.importNotes(file,"Bearer token")); verify(tokens).extractUserId("Bearer token"); }
    // Returns not found for an unknown batch execution after token validation.
    @Test void reportsMissingExecution() { when(tokens.extractUserId("Bearer token")).thenReturn(1L); when(repository.getJobExecution(15L)).thenReturn(null); assertEquals(404,assertThrows(ResponseStatusException.class,()->service.getStatus(15L,"Bearer token")).getStatusCode().value()); }
}
