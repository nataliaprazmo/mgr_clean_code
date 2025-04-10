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
    // T9 wyeliminowanie magicznej liczby
    private static final int MAX_ASCII_CHARACTER_CODE = 127;
    private static final String USERNAME_UNICODE_ERROR = "Username cannot contain Unicode characters";
    private static final String PASSWORD_UNICODE_ERROR = "Password cannot contain Unicode characters";

    @Around("execution(* tomasz.test.controllers.RegisterController.registerUser(..)) || " +
            "execution(* tomasz.test.controllers.UserController.register(..))")
    public Object validateCredentials(ProceedingJoinPoint joinPoint) throws Throwable {
        // T9 skrócenie metody
//        Object[] args = joinPoint.getArgs();
//
//        for (Object arg : args) {
//            if (arg instanceof User) {
//                User user = (User) arg;
//                String username = user.getUsername();
//                String password = user.getPassword();
//
//                if (containsUnicodeCharacters(username)) {
//                    throw new Exception("Username cannot contain Unicode characters");
//                }
//
//                if (containsUnicodeCharacters(password)) {
//                    throw new Exception("Password cannot contain Unicode characters");
//                }
//            }
//        }
        validateUserCredentialsInArguments(joinPoint.getArgs());
        return joinPoint.proceed();
    }

    // T9 jedna rola funkcji
    private void validateUserCredentialsInArguments(Object[] methodArguments) throws Exception {
        for (Object argument : methodArguments) {
            if (argument instanceof User) {
                validateUserCredentials((User) argument);
            }
        }
    }

    // T9 jedna rola funkcji
    private void validateUserCredentials(User user) throws Exception {
        validateTextForUnicodeCharacters(user.getUsername(), USERNAME_UNICODE_ERROR);
        validateTextForUnicodeCharacters(user.getPassword(), PASSWORD_UNICODE_ERROR);
    }

    // T9 jedna rola funkcji
    private void validateTextForUnicodeCharacters(String text, String errorMessage) throws Exception {
        if (containsUnicodeCharacters(text)) {
            throw new Exception(errorMessage);
        }
    }

    private boolean containsUnicodeCharacters(String text) {
        if (text == null) {
            return false;
        }
        
//        for (char c : text.toCharArray()) {
//            // T9 wyeliminowanie magicznej liczby
//            if (c > ASCII_RANGE) {
//                return true;
//            }
//        }
//        return false;
        return text.chars().anyMatch(this::isUnicodeCharacter);
    }

    // T9 jedna rola funkcji
    private boolean isUnicodeCharacter(int characterCode) {
        return characterCode > MAX_ASCII_CHARACTER_CODE;
    }
}
