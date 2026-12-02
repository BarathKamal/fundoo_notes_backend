package com.bridgelabz.fundoo_notes_backend.service.impl;

import org.springframework.stereotype.Service;

/**
 * Provides isolated test methods for verifying UC20 AOP advice behavior.
 * It deliberately exposes a normal and an exceptional service path.
 */

// UC20: Aspect-Oriented Programming (AOP)
@Service
public class AopTestService {

    // Returns a successful test value through the service pointcut.
    public String getSuccessfulValue() {
        return "AOP works";
    }

    // Throws a test exception so advice exception propagation can be verified.
    public void throwTestException() {
        throw new IllegalStateException("AOP test exception");
    }
}
