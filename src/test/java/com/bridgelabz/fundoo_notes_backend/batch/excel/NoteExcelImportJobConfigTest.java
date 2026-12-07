package com.bridgelabz.fundoo_notes_backend.batch.excel;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Excel import job configuration metadata and bean declarations.
 * Confirms the job, step, reader, processor, and writer are exposed.
 */
class NoteExcelImportJobConfigTest {
    // Declares the configuration as a Spring configuration class.
    @Test void isSpringConfiguration() { assertTrue(NoteExcelImportJobConfig.class.isAnnotationPresent(Configuration.class)); }
    // Uses the expected stable job name for Excel imports.
    @Test void exposesExpectedJobName() { assertEquals("noteExcelImportJob", NoteExcelImportJobConfig.JOB_NAME); }
    // Declares a step-scoped reader bean for per-job workbook paths.
    @Test void readerBeanIsStepScoped() throws Exception { Method method=NoteExcelImportJobConfig.class.getMethod("noteExcelReader",String.class); assertTrue(method.isAnnotationPresent(StepScope.class)); }
    // Declares the processor bean through a Spring bean factory method.
    @Test void processorIsSpringBean() throws Exception { Method method=find("noteExcelProcessor"); assertTrue(method.isAnnotationPresent(Bean.class)); }
    // Declares writer, step, and job bean factory methods.
    @Test void writerStepAndJobAreSpringBeans() throws Exception { assertTrue(find("noteExcelWriter").isAnnotationPresent(Bean.class)); assertTrue(find("noteExcelImportStep").isAnnotationPresent(Bean.class)); assertTrue(find("noteExcelImportJob").isAnnotationPresent(Bean.class)); }
    // Finds a declared configuration bean method by its name.
    private Method find(String name) { return java.util.Arrays.stream(NoteExcelImportJobConfig.class.getDeclaredMethods()).filter(m->m.getName().equals(name)).findFirst().orElseThrow(); }
}
