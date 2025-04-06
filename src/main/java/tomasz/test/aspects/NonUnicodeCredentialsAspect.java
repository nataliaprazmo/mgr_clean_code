package tomasz.test.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import tomasz.test.models.user.User;
import tomasz.test.exceptions.LoginException;

@Aspect
@Component
public class NonUnicodeCredentialsAspect {

    @Around("execution(* tomasz.test.controllers.RegisterController.registerUser(..)) || " +
            "execution(* tomasz.test.controllers.UserController.register(..))")
    public Object validateCredentials(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        
        for (Object arg : args) {
            if (arg instanceof User) {
                User user = (User) arg;
                String username = user.getUsername();
                String password = user.getPassword();
                
                if (containsUnicodeCharacters(username)) {
                    throw new Exception("Username cannot contain Unicode characters");
                }
                
                if (containsUnicodeCharacters(password)) {
                    throw new Exception("Password cannot contain Unicode characters");
                }
            }
        }
        
        return joinPoint.proceed();
    }

    private boolean containsUnicodeCharacters(String text) {
        if (text == null) {
            return false;
        }
        
        for (char c : text.toCharArray()) {
            if (c > 127) { // ASCII range is 0-127
                return true;
            }
        }
        return false;
    }
}
