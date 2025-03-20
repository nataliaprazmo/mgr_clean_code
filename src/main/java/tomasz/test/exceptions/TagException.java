package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class TagException extends CustomException {
    private TagException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }

    public static TagException fromMessage(String message) {
        return new TagException(message);
    }
}
