package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class CommandException extends CustomException {
    public CommandException(String message, HttpStatus status) {
        super(message, status);
    }
}
