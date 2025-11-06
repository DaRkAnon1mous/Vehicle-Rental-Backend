package in.sp.main.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    // Pointcut for all controller methods in your app
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerPointcut() {}

    // Pointcut for all service methods in your app
    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void servicePointcut() {}

    // Log before controller methods
    @Before("controllerPointcut()")
    public void logBeforeController(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logger.info("[CONTROLLER] {}.{}() called with args = {}",
                signature.getDeclaringTypeName(),
                signature.getName(),
                Arrays.toString(joinPoint.getArgs())
        );
    }

    // Log after controller methods
    @AfterReturning(pointcut = "controllerPointcut()", returning = "result")
    public void logAfterController(JoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logger.info("[CONTROLLER] {}.{}() returned = {}",
                signature.getDeclaringTypeName(),
                signature.getName(),
                result
        );
    }

    // Log before service methods
    @Before("servicePointcut()")
    public void logBeforeService(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logger.info("[SERVICE] {}.{}() called with args = {}",
                signature.getDeclaringTypeName(),
                signature.getName(),
                Arrays.toString(joinPoint.getArgs())
        );
    }

    // Log after service methods
    @AfterReturning(pointcut = "servicePointcut()", returning = "result")
    public void logAfterService(JoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logger.info("[SERVICE] {}.{}() returned = {}",
                signature.getDeclaringTypeName(),
                signature.getName(),
                result
        );
    }

    // Optionally, log exceptions
    @AfterThrowing(pointcut = "controllerPointcut() || servicePointcut()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logger.error("[EXCEPTION] {}.{}() threw exception: {}",
                signature.getDeclaringTypeName(),
                signature.getName(),
                ex.getMessage(), ex
        );
    }
}