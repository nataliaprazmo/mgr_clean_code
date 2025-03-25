package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class LoginException extends CustomException {
    private LoginException(String message, HttpStatus status) {
        super(message, status);
    }

    public static LoginException invalidCredentials() {
        return new LoginException("Invalid username or password", HttpStatus.UNAUTHORIZED);
    }

    public static LoginException accountLocked() {
        return new LoginException("Account is locked", HttpStatus.FORBIDDEN);
    }

    public static LoginException accountDisabled() {
        return new LoginException("Account is disabled", HttpStatus.FORBIDDEN);
    }

    public static LoginException sessionExpired() {
        return new LoginException("Session has expired", HttpStatus.UNAUTHORIZED);
    }
}
