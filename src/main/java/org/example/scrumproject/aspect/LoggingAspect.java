package org.example.scrumproject.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Traces service calls with their duration, at DEBUG level only.
 * Enable with {@code logging.level.org.example.scrumproject.aspect=DEBUG}; off by default because
 * one line per call floods the logs. Durations for monitoring come from Micrometer/Actuator instead.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("execution(* org.example.scrumproject.service.*.*(..))")
    public Object logMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!log.isDebugEnabled()) {
            return joinPoint.proceed();
        }

        String method = joinPoint.getSignature().toShortString();
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            log.debug("{} took {} ms", method, (System.nanoTime() - start) / 1_000_000);
        }
    }
}
