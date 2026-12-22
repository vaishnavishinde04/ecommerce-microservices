package com.ecommerce.app.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = 
            LoggerFactory.getLogger(LoggingAspect.class);

    // pointcut — applies to all service methods
    @Pointcut("execution(* com.ecommerce.app.service.*.*(..))")
    public void serviceLayer() {}

    // pointcut — applies to all controller methods
    @Pointcut("execution(* com.ecommerce.app.controller.*.*(..))")
    public void controllerLayer() {}

    // runs BEFORE every service method
    @Before("serviceLayer()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("METHOD CALLED: {}.{}() with args: {}",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    // runs AFTER every service method (success or failure)
    @After("serviceLayer()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("METHOD COMPLETED: {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }

    // runs AFTER successful return
    @AfterReturning(pointcut = "serviceLayer()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("METHOD RETURNED: {}.{}() → {}",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName(),
                result != null ? result.getClass().getSimpleName() : "null");
    }

    // runs AFTER exception thrown
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        log.error("EXCEPTION IN: {}.{}() → {} : {}",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    // runs AROUND — measures execution time
    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) 
            throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getTarget()
                                     .getClass()
                                     .getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;
            log.info("PERFORMANCE: {} executed in {}ms", 
                     methodName, duration);
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("PERFORMANCE: {} failed after {}ms", 
                      methodName, duration);
            throw ex;
        }
    }
}