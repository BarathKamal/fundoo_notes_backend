package com.bridgelabz.fundoo_notes_backend.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Measures execution time for methods in the service package and subpackages.
 * Calls proceed exactly once and propagates exceptions unchanged.
 */

// UC20: Aspect-Oriented Programming (AOP)
@Aspect
@Component
public class ServicePerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(ServicePerformanceAspect.class);

    // Defines the shared service package execution pointcut.
    @Pointcut("execution(* com.bridgelabz.fundoo_notes_backend.service..*(..))")
    public void serviceMethods() {
    }

    // Measures method duration and rethrows any exception from the target method.
    @Around("serviceMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            log.info("Service method {} executed in {} ms",
                    joinPoint.getSignature().toShortString(), durationMs);
            return result;
        } catch (Throwable throwable) {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            log.warn("Service method {} failed in {} ms",
                    joinPoint.getSignature().toShortString(), durationMs);
            throw throwable;
        }
    }
}
