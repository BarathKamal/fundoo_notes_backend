package com.bridgelabz.fundoo_notes_backend.controller;

import com.bridgelabz.fundoo_notes_backend.batch.excel.NoteExcelImportService;
import com.bridgelabz.fundoo_notes_backend.dto.response.BatchExecutionResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests Excel import endpoints, response bodies, and service delegation.
 * Confirms upload and execution status routes forward their inputs.
 */
class NoteExcelImportControllerTest {
    private NoteExcelImportService service; private NoteExcelImportController controller;
    // Creates the controller with an isolated Excel import service.
    @BeforeEach void setUp() { service=mock(NoteExcelImportService.class); controller=new NoteExcelImportController(service); }
    // Maps the controller to the expected Excel import base route.
    @Test void declaresBaseRoute() { assertEquals("/api/batch/excel/notes",NoteExcelImportController.class.getAnnotation(RequestMapping.class).value()[0]); }
    // Returns the service upload result with HTTP 200.
    @Test void uploadReturnsSuccessfulResponse() throws Exception { var file=new MockMultipartFile("file","n.xlsx","application/octet-stream",new byte[]{1}); var expected=new BatchExecutionResponseDto(3L,"STARTED"); when(service.importNotes(file,"Bearer t")).thenReturn(expected); var response=controller.upload(file,"Bearer t"); assertEquals(HttpStatus.OK,response.getStatusCode()); assertSame(expected,response.getBody()); }
    // Delegates the uploaded file and authorization header to the service.
    @Test void uploadDelegatesInputs() throws Exception { var file=new MockMultipartFile("file","n.xlsx","application/octet-stream",new byte[]{1}); when(service.importNotes(file,"Bearer t")).thenReturn(new BatchExecutionResponseDto()); controller.upload(file,"Bearer t"); verify(service).importNotes(file,"Bearer t"); }
    // Returns the requested execution status from the service.
    @Test void statusReturnsServiceResponse() { var expected=new BatchExecutionResponseDto(3L,"COMPLETED"); when(service.getStatus(3L,"Bearer t")).thenReturn(expected); var response=controller.getStatus(3L,"Bearer t"); assertEquals(HttpStatus.OK,response.getStatusCode()); assertSame(expected,response.getBody()); }
    // Delegates the execution identifier and authorization header for status.
    @Test void statusDelegatesInputs() { when(service.getStatus(9L,"Bearer t")).thenReturn(new BatchExecutionResponseDto()); controller.getStatus(9L,"Bearer t"); verify(service).getStatus(9L,"Bearer t"); }
}
