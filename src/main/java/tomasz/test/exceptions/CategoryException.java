package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class CategoryException extends CustomException {
    private CategoryException(String message, HttpStatus status) {
        super(message, status);
    }

    public static CategoryException notFound() {
        return new CategoryException("Category not found", HttpStatus.NOT_FOUND);
    }

    public static CategoryException nameExists() {
        return new CategoryException("Category with this name already exists", HttpStatus.CONFLICT);
    }

    public static CategoryException cannotDelete() {
        return new CategoryException("Cannot delete category with associated posts", HttpStatus.BAD_REQUEST);
    }

    public static CategoryException invalidName() {
        return new CategoryException("Invalid category name", HttpStatus.BAD_REQUEST);
    }
}
