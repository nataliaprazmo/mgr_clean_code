package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class UserException extends CustomException {
    private UserException(String message, HttpStatus status) {
        super(message, status);
    }

    public static UserException notFound() {
        return new UserException("User not found", HttpStatus.NOT_FOUND);
    }

    public static UserException lastAdmin() {
        return new UserException("Cannot remove or delete the last admin", HttpStatus.BAD_REQUEST);
    }

    public static UserException usernameExists() {
        return new UserException("Username already exists", HttpStatus.CONFLICT);
    }

    public static UserException emailExists() {
        return new UserException("Email already exists", HttpStatus.CONFLICT);
    }
}
