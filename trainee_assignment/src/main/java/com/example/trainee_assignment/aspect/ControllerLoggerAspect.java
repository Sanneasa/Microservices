package com.example.trainee_assignment.aspect;


import jakarta.servlet.ServletRequestAttributeEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Component
@Aspect
public class ControllerLoggerAspect {

    private final Logger logger = LoggerFactory.getLogger(ControllerLoggerAspect.class);
    // Pointcut all controller method

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) || " +
            "within(@org.springframework.stereotype.Controller *)")
    public void controllerMethods() {}


    // Alternative pointcut for specific package
    @Pointcut("execution(* com.example.trainee_assignment..*(..))")
    public void controllerPackage() {}

    // Log before method execution
    @Before("controllerMethods()")
    public void  logBefore(JoinPoint joinPoint) {

        HttpServletRequest request = getCurrentRequest();
        if(request == null ) {
            logger.info("======= REQUEST START =========");
            logger.info("HTTP Method: {}", request.getMethod());
            logger.info("URL: {}", request.getRequestURI().toString());
            logger.info("URL: {}", request.getRequestURI());
            logger.info("Controller Method: {}.{}",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName()
                    );
            logger.info("Method Args: {}", Arrays.toString(joinPoint.getArgs()));
            logger.info("Remote Address: {}", request.getRemoteAddr());
        }

    }
    // Logger after method execution ( both success and exception)
    @After("controllerMethods()")
    public void logAfter(JoinPoint joinPoint ) {
        logger.info("==== REQUEST END ====");
    }

    // Log successfully method execution with return value
    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("Method executed successfully : {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
        logger.info("Return value {}", result);
    }

    // Log execution cases
    @AfterThrowing(pointcut = "controllerMethods()", throwing = "exception")
    public void logExceptionTime(JoinPoint joinPoint , Exception exception) {
        logger.info("Exception in method: {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());

        logger.info("Exception message: {}", exception.getMessage());
        logger.info("Exception: ", exception);
    }

    //  Around advice for exception measurement
    @Around("controllerMethods()")
    public Object logExceptionTime(ProceedingJoinPoint joinPoint) throws Throwable{
        long startTime = System.currentTimeMillis();
        try {

            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long executionTime  = endTime - startTime;

            logger.info("Method: {}.{} execution in {} ms",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(),
                    executionTime
                    );
            return result;
        }catch (Exception e) {

            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            logger.error("Method: {}.{} failed after {} ms",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(),
                    executionTime
                    );

            throw e;
        }
    }

    private HttpServletRequest getCurrentRequest () {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            return  attributes.getRequest();
        } catch (IllegalStateException e) {
            logger.warn("No current request found");
            return null ;        }
    }


}



