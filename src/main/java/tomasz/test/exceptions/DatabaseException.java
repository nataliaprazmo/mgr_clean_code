package tomasz.test.exceptions;

public class DatabaseException extends RuntimeException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public static DatabaseException driverNotFound(Throwable cause) {
        return new DatabaseException("H2 database driver not found", cause);
    }

    public static DatabaseException connectionFailed(Throwable cause) {
        return new DatabaseException("H2 database connection failed", cause);
    }

    public static DatabaseException connectionInitializationFailed(Throwable cause) {
        return new DatabaseException("Failed to initialize H2 database connection", cause);
    }

    public static DatabaseException connectionCloseFailed(Throwable cause) {
        return new DatabaseException("Failed to close H2 database connection", cause);
    }

    public static DatabaseException databaseSchemaInitializationFailed(Throwable cause) {
        return new DatabaseException("Failed to initialize logs table schema", cause);
    }
}