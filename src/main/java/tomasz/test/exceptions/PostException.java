package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class PostException extends CustomException {
    private PostException(String message, HttpStatus status) {
        super(message, status);
    }

    public static PostException notFound() {
        return new PostException("Post not found", HttpStatus.NOT_FOUND);
    }

    public static PostException unauthorized() {
        return new PostException("You are not authorized to perform this action", HttpStatus.FORBIDDEN);
    }

    public static PostException invalidCategory() {
        return new PostException("Invalid or non-existent category", HttpStatus.BAD_REQUEST);
    }

    public static PostException emptyContent() {
        return new PostException("Post content cannot be empty", HttpStatus.BAD_REQUEST);
    }

    public static PostException titleTooLong() {
        return new PostException("Post title exceeds maximum length", HttpStatus.BAD_REQUEST);
    }

    // needed for L1 builder
    public static PostException fromMessage(String message) {
        return new PostException(message, HttpStatus.BAD_REQUEST);
    }
}
