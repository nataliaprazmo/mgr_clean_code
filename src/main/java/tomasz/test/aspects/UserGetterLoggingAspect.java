package tomasz.test.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.LogLevel;
import javax.annotation.PostConstruct;

@Aspect
@Component
public class UserGetterLoggingAspect {

    private final DatabaseLogger logger;

    @Autowired
    public UserGetterLoggingAspect() {
        this.logger = DatabaseLogger.getInstance();
    }

    @PostConstruct
    public void init() {
        System.out.println("UserGetterLoggingAspect initialized");
        logger.log(LogLevel.INFO, "UserGetterLoggingAspect initialized");
    }

    @Pointcut("execution(* org.springframework.security.core.userdetails.UserDetails+.get*(..))")
    public void userDetailsGetterMethods() {}
    
    @Pointcut("execution(* org.springframework.security.core.Authentication+.*(..))")
    public void authenticationMethods() {}
    
    @Pointcut("execution(* org.springframework.security.authentication.*.*(..))")
    public void authenticationRelatedMethods() {}

    @Before("userDetailsGetterMethods() || authenticationMethods() || authenticationRelatedMethods()")
    public void logGetterCall(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String message = "Security method called: " + className + "." + methodName + "()";
        System.out.println(message);
        logger.log(LogLevel.INFO, message);
    }
}
