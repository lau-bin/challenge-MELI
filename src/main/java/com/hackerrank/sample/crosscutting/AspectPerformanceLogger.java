package com.hackerrank.sample.crosscutting;


import lombok.CustomLog;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Aspect
@Component
@Slf4j
@Profile("PROFILING")
public class AspectPerformanceLogger {
    // Pointcut: any public method in @Controller packages
    @Pointcut(
            "@within(org.springframework.stereotype.Controller) || " +
                    "@within(org.springframework.web.bind.annotation.RestController)"
    )
    public void controllerTypes() {
    }

    @SuppressWarnings("ProhibitedExceptionDeclared")
    @Around("controllerTypes()")
    public Object logTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            String method = pjp.getSignature().toShortString();
            log.info("[⏱] {} executed in {} ms", method, duration);
        }
    }
}
