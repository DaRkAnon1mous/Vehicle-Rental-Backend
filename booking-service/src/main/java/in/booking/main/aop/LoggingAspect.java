package in.booking.main.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    // Log all controller methods
    @Around("execution(* in.booking.main.controller..*(..))")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        logger.info("[CONTROLLER] {}.{}() called with args = {}",
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            joinPoint.getArgs());
        try {
            Object result = joinPoint.proceed();
            logger.info("[CONTROLLER] {}.{}() returned = {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
            return result;
        } catch (Throwable t) {
            logger.error("[CONTROLLER] {}.{}() threw exception: '{}'",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                t.toString());
            throw t;
        }
    }

    // Log all service methods
    @Around("execution(* in.booking.main.service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        logger.info("[SERVICE] {}.{}() called with args = {}",
            joinPoint.getSignature().getDeclaringTypeName(),
            joinPoint.getSignature().getName(),
            joinPoint.getArgs());
        try {
            Object result = joinPoint.proceed();
            logger.info("[SERVICE] {}.{}() returned = {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
            return result;
        } catch (Throwable t) {
            logger.error("[SERVICE] {}.{}() threw exception: '{}'",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                t.toString());
            throw t;
        }
    }
}