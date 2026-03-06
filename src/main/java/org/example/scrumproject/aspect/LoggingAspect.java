package org.example.scrumproject.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Around("execution(* org.example.scrumproject.service.*.*(..))")
    public Object logMethods(ProceedingJoinPoint joinPoint) throws Throwable {

        log.info("Entering: {}", joinPoint.getSignature().getName());

        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long time = System.currentTimeMillis() - start;

        log.info("Exiting: {} | Execution time: {} ms",
                joinPoint.getSignature().getName(), time);

        return result;
    }
}
