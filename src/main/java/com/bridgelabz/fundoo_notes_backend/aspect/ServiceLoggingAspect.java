package com.bridgelabz.fundoo_notes_backend.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Logs service method execution start and completion through SLF4J.
 * Its pointcut is restricted to interfaces and implementations in the service package.
 */

// UC20: Aspect-Oriented Programming (AOP)
@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    // Defines the package-wide service execution pointcut.
    @Pointcut("execution(* com.bridgelabz.fundoo_notes_backend.service..*(..))")
    public void serviceMethods() {
    }

    // Logs immediately before a service method begins execution.
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.debug("Starting service method: {}", joinPoint.getSignature().toShortString());
    }

    // Logs after a service method completes normally or with an exception.
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.debug("Finished service method: {}", joinPoint.getSignature().toShortString());
    }
}
