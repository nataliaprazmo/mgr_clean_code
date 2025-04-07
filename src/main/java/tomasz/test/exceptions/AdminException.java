package tomasz.test.exceptions;

import org.springframework.http.HttpStatus;

public class AdminException extends CustomException {
    private AdminException(String message, HttpStatus status) {
        super(message, status);
    }

    public static AdminException insufficientPrivileges() {
        return new AdminException("Insufficient administrative privileges", HttpStatus.FORBIDDEN);
    }

    public static AdminException cannotModifySuper() {
        return new AdminException("Cannot modify superadmin account", HttpStatus.FORBIDDEN);
    }

    public static AdminException invalidOperation() {
        return new AdminException("Invalid administrative operation", HttpStatus.BAD_REQUEST);
    }

    public static AdminException cannotCreateAdmin() {
        return new AdminException("Failed to create admin user", HttpStatus.FORBIDDEN);
    }
}
