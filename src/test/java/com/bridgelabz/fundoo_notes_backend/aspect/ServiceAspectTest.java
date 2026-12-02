package com.bridgelabz.fundoo_notes_backend.aspect;

import com.bridgelabz.fundoo_notes_backend.service.impl.AopTestService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies UC20 before, after, and around advice behavior.
 * Tests normal service execution and exception propagation through the proxy.
 */

// UC20: Aspect-Oriented Programming (AOP)
@EnableAspectJAutoProxy
@SpringBootTest(classes = {
        AopTestService.class,
        ServiceLoggingAspect.class,
        ServicePerformanceAspect.class
})
class ServiceAspectTest {

    @Autowired
    private AopTestService aopTestService;

    private ListAppender<ILoggingEvent> loggingAppender;
    private ListAppender<ILoggingEvent> performanceAppender;

    // Attaches in-memory log appenders at debug/info levels for aspect verification.
    @BeforeEach
    void attachAspectLoggers() {
        Logger loggingLogger = (Logger) org.slf4j.LoggerFactory.getLogger(ServiceLoggingAspect.class);
        loggingLogger.setLevel(Level.DEBUG);
        loggingAppender = new ListAppender<>();
        loggingAppender.start();
        loggingLogger.addAppender(loggingAppender);

        Logger performanceLogger = (Logger) org.slf4j.LoggerFactory.getLogger(ServicePerformanceAspect.class);
        performanceLogger.setLevel(Level.DEBUG);
        performanceAppender = new ListAppender<>();
        performanceAppender.start();
        performanceLogger.addAppender(performanceAppender);
    }

    // Detaches in-memory log appenders after each aspect test.
    @AfterEach
    void detachAspectLoggers() {
        Logger loggingLogger = (Logger) org.slf4j.LoggerFactory.getLogger(ServiceLoggingAspect.class);
        loggingLogger.detachAppender(loggingAppender);
        Logger performanceLogger = (Logger) org.slf4j.LoggerFactory.getLogger(ServicePerformanceAspect.class);
        performanceLogger.detachAppender(performanceAppender);
    }

    // Verifies before and after advice run around a successful service method.
    @Test
    void beforeAndAfterAdviceExecute() {
        assertTrue(AopUtils.isAopProxy(aopTestService));
        assertEquals("AOP works", aopTestService.getSuccessfulValue());

        assertTrue(loggingAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("Starting service method")));
        assertTrue(loggingAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("Finished service method")));
    }

    // Verifies around advice measures successful execution time.
    @Test
    void aroundAdviceMeasuresExecutionTime() {
        assertEquals("AOP works", aopTestService.getSuccessfulValue());

        assertTrue(performanceAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("executed in")));
        assertTrue(performanceAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("ms")));
    }

    // Verifies exceptions continue to propagate unchanged through around advice.
    @Test
    void exceptionsPropagateCorrectly() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aopTestService.throwTestException()
        );

        assertEquals("AOP test exception", exception.getMessage());
        assertTrue(loggingAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("Starting service method")));
        assertTrue(performanceAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("failed in")));
        assertTrue(loggingAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("Finished service method")));
    }
}
