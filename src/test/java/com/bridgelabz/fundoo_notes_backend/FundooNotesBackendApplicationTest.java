package com.bridgelabz.fundoo_notes_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the Spring Boot application entry point and its launch contract.
 * Covers the startup class metadata and main method signature with JUnit.
 */
class FundooNotesBackendApplicationTest {
    // Confirms the entry point has Spring Boot configuration.
    @Test void applicationClassHasSpringBootAnnotation() { assertNotNull(FundooNotesBackendApplication.class.getAnnotation(SpringBootApplication.class)); }
    // Confirms the entry point uses the expected package.
    @Test void applicationClassUsesProjectPackage() { assertEquals("com.bridgelabz.fundoo_notes_backend", FundooNotesBackendApplication.class.getPackageName()); }
    // Confirms the entry point is concrete.
    @Test void applicationClassIsConcrete() { assertTrue(!Modifier.isAbstract(FundooNotesBackendApplication.class.getModifiers())); }
    // Confirms the main method is declared and public.
    @Test void mainMethodIsPublic() throws NoSuchMethodException { assertTrue(Modifier.isPublic(mainMethod().getModifiers())); }
    // Confirms the main method is static.
    @Test void mainMethodIsStatic() throws NoSuchMethodException { assertTrue(Modifier.isStatic(mainMethod().getModifiers())); }
    // Confirms the main method returns no value.
    @Test void mainMethodReturnsVoid() throws NoSuchMethodException { assertEquals(void.class, mainMethod().getReturnType()); }
    // Locates the application's standard Java entry point.
    private Method mainMethod() throws NoSuchMethodException { return FundooNotesBackendApplication.class.getDeclaredMethod("main", String[].class); }
}
