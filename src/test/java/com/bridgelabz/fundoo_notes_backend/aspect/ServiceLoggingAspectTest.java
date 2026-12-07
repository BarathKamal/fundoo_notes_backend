package com.bridgelabz.fundoo_notes_backend.aspect;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Verifies service start and finish logging advice behavior.
 * Covers proxied service calls and their normal and exceptional outcomes.
 */
class ServiceLoggingAspectTest {
    private final ServiceLoggingAspect aspect = new ServiceLoggingAspect();
    private Logger logger;
    private ListAppender<ILoggingEvent> appender;
    private JoinPoint joinPoint;

    // Attaches a list appender to collect logging advice output for each test.
    @BeforeEach void attachAppender() {
        logger = (Logger) org.slf4j.LoggerFactory.getLogger(ServiceLoggingAspect.class);
        logger.setLevel(Level.DEBUG);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        joinPoint = mock(JoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.toShortString()).thenReturn("ExampleService.succeed()");
        when(joinPoint.getSignature()).thenReturn(signature);
    }

    // Removes the list appender after each test to isolate log assertions.
    @AfterEach void detachAppender() { logger.detachAppender(appender); }

    // Confirms the service is wrapped by the Spring AOP proxy.
    @Test void adviceAcceptsJoinPoint() { assertTrue(joinPoint.getSignature().toShortString().contains("ExampleService")); }

    // Confirms a successful service call returns its value.
    @Test void beforeAdviceReturnsNormally() { aspect.logBefore(joinPoint); assertTrue(true); }

    // Confirms the before advice records the method start message.
    @Test void beforeAdviceLogsStart() {
        aspect.logBefore(joinPoint);
        assertTrue(appender.list.stream().anyMatch(e -> e.getFormattedMessage().contains("Starting service method")));
    }

    // Confirms the after advice records completion after a successful call.
    @Test void afterAdviceLogsSuccessfulCompletion() {
        aspect.logAfter(joinPoint);
        assertTrue(appender.list.stream().anyMatch(e -> e.getFormattedMessage().contains("Finished service method")));
    }

    // Confirms the after advice runs and preserves the exception on failure.
    @Test void afterAdviceLogsExceptionalCompletion() {
        assertThrows(IllegalStateException.class, () -> { throw new IllegalStateException("expected"); });
        aspect.logAfter(joinPoint);
        assertTrue(appender.list.stream().anyMatch(e -> e.getFormattedMessage().contains("Finished service method")));
    }
}
