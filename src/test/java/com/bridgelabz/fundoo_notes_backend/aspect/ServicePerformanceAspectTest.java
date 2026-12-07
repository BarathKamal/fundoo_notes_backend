package com.bridgelabz.fundoo_notes_backend.aspect;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Verifies execution timing advice for service methods.
 * Covers successful results, timing logs, and exception propagation.
 */
class ServicePerformanceAspectTest {
    private final ServicePerformanceAspect aspect = new ServicePerformanceAspect();
    private Logger logger;
    private ListAppender<ILoggingEvent> appender;
    private ProceedingJoinPoint joinPoint;
    private static final IllegalStateException FAILURE = new IllegalStateException("expected");

    // Attaches a list appender to capture performance advice messages.
    @BeforeEach void attachAppender() {
        logger = (Logger) org.slf4j.LoggerFactory.getLogger(ServicePerformanceAspect.class);
        logger.setLevel(Level.INFO);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.toShortString()).thenReturn("ExampleService.succeed()");
        when(joinPoint.getSignature()).thenReturn(signature);
    }

    // Removes the list appender after each test to avoid shared log state.
    @AfterEach void detachAppender() { logger.detachAppender(appender); }

    // Confirms the around advice returns the target method result.
    @Test void successfulCallReturnsValue() throws Throwable {
        when(joinPoint.proceed()).thenReturn("timed");
        assertEquals("timed", aspect.measureExecutionTime(joinPoint));
    }

    // Confirms the successful call logs the elapsed duration.
    @Test void successfulCallLogsDuration() {
        try { when(joinPoint.proceed()).thenReturn("timed"); aspect.measureExecutionTime(joinPoint); }
        catch (Throwable throwable) { throw new AssertionError(throwable); }
        assertTrue(appender.list.stream().anyMatch(e -> e.getFormattedMessage().contains("executed in")
                && e.getFormattedMessage().contains("ms")));
    }

    // Confirms non-string return values pass through the advice unchanged.
    @Test void preservesNonStringReturnValue() throws Throwable {
        when(joinPoint.proceed()).thenReturn(42);
        assertEquals(42, aspect.measureExecutionTime(joinPoint));
    }

    // Confirms failed calls log the elapsed duration.
    @Test void failedCallLogsDuration() {
        try { when(joinPoint.proceed()).thenThrow(FAILURE); }
        catch (Throwable throwable) { throw new AssertionError(throwable); }
        assertThrows(IllegalStateException.class, () -> aspect.measureExecutionTime(joinPoint));
        assertTrue(appender.list.stream().anyMatch(e -> e.getFormattedMessage().contains("failed in")));
    }

    // Confirms the advice rethrows the original target exception instance.
    @Test void propagatesOriginalException() {
        try { when(joinPoint.proceed()).thenThrow(FAILURE); }
        catch (Throwable throwable) { throw new AssertionError(throwable); }
        assertSame(FAILURE, assertThrows(IllegalStateException.class, () -> aspect.measureExecutionTime(joinPoint)));
    }
}
