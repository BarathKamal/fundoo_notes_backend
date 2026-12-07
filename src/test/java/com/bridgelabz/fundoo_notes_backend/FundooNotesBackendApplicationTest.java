package com.bridgelabz.fundoo_notes_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the Spring Boot application entry point and its launch contract.
 * Keeps the startup class metadata and main method signature covered by JUnit.
 */
class FundooNotesBackendApplicationTest {

    // Confirms that the application entry point is annotated for Spring Boot.
    @Test
    void applicationClassHasSpringBootAnnotation() {
        assertNotNull(FundooNotesBackendApplication.class.getAnnotation(SpringBootApplication.class));
    }

    // Confirms that the application entry point uses the expected package.
    @Test
    void applicationClassUsesProjectPackage() {
        assertEquals("com.bridgelabz.fundoo_notes_backend",
                FundooNotesBackendApplication.class.getPackageName());
    }

    // Confirms that the application entry point can be instantiated.
    @Test
    void applicationClassIsConcrete() {
        assertTrue(!Modifier.isAbstract(FundooNotesBackendApplication.class.getModifiers()));
    }

    // Confirms that a public main method is declared on the application class.
    @Test
    void mainMethodIsDeclaredOnApplicationClass() throws NoSuchMethodException {
        Method mainMethod = FundooNotesBackendApplication.class.getDeclaredMethod("main", String[].class);
        assertTrue(Modifier.isPublic(mainMethod.getModifiers()));
    }

    // Confirms that the application main method is static.
    @Test
    void mainMethodIsStatic() throws NoSuchMethodException {
        Method mainMethod = FundooNotesBackendApplication.class.getDeclaredMethod("main", String[].class);
        assertTrue(Modifier.isStatic(mainMethod.getModifiers()));
    }

    // Confirms that the application main method returns no value.
    @Test
    void mainMethodReturnsVoid() throws NoSuchMethodException {
        Method mainMethod = FundooNotesBackendApplication.class.getDeclaredMethod("main", String[].class);
        assertEquals(void.class, mainMethod.getReturnType());
    }
}
