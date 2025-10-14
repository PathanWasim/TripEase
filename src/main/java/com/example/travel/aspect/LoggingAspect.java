package com.example.travel.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect for logging method calls and performance monitoring
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut for all service methods
     */
    @Pointcut("execution(* com.example.travel.service.*.*(..))")
    public void serviceMethods() {}

    /**
     * Pointcut for all controller methods
     */
    @Pointcut("execution(* com.example.travel.controller.*.*(..))")
    public void controllerMethods() {}

    /**
     * Pointcut for all repository methods
     */
    @Pointcut("execution(* com.example.travel.repository.*.*(..))")
    public void repositoryMethods() {}

    /**
     * Log method entry for service methods
     */
    @Before("serviceMethods()")
    public void logServiceMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();
        
        logger.debug("Entering service method: {}.{} with arguments: {}", 
                    className, methodName, Arrays.toString(args));
    }

    /**
     * Log method exit for service methods
     */
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logServiceMethodExit(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        logger.debug("Exiting service method: {}.{} with result: {}", 
                    className, methodName, result != null ? result.getClass().getSimpleName() : "null");
    }

    /**
     * Log exceptions in service methods
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logServiceMethodException(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        logger.error("Exception in service method: {}.{} - {}: {}", 
                    className, methodName, exception.getClass().getSimpleName(), exception.getMessage());
    }

    /**
     * Log and measure performance of controller methods
     */
    @Around("controllerMethods()")
    public Object logControllerMethodPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        long startTime = System.currentTimeMillis();
        
        try {
            logger.debug("Executing controller method: {}.{}", className, methodName);
            Object result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;
            logger.debug("Controller method: {}.{} executed in {} ms", 
                        className, methodName, executionTime);
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("Controller method: {}.{} failed after {} ms - {}: {}", 
                        className, methodName, executionTime, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Log slow database operations
     */
    @Around("repositoryMethods()")
    public Object logSlowDatabaseOperations(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log slow queries (> 100ms)
            if (executionTime > 100) {
                logger.warn("Slow database operation detected: {}.{} took {} ms", 
                           className, methodName, executionTime);
            } else {
                logger.debug("Database operation: {}.{} completed in {} ms", 
                            className, methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("Database operation: {}.{} failed after {} ms - {}: {}", 
                        className, methodName, executionTime, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Log security-related operations
     */
    @Pointcut("execution(* com.example.travel.service.InputSanitizationService.*(..))")
    public void securityMethods() {}

    @AfterReturning(pointcut = "securityMethods() && args(input)", returning = "result")
    public void logSecurityOperations(JoinPoint joinPoint, String input, Object result) {
        String methodName = joinPoint.getSignature().getName();
        
        if (methodName.contains("containsMaliciousContent") && result instanceof Boolean && (Boolean) result) {
            logger.warn("Malicious content detected in input sanitization: method={}, input_length={}", 
                       methodName, input != null ? input.length() : 0);
        }
    }
}