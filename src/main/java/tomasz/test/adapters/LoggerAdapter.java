package tomasz.test.adapters;

import org.springframework.http.HttpStatus;
import tomasz.test.exceptions.CustomException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.LogLevel;
import tomasz.test.loggers.Logger;

// start L2 adapter
public class LoggerAdapter implements Logger {
    // Znacząca nazwa zmiennej
//    DatabaseLogger dbLogger;
    DatabaseLogger databaseLogger;

    public LoggerAdapter(DatabaseLogger databaseLogger) {
        this.databaseLogger = databaseLogger;
    }

    @Override
//    public void log(LogLevel level, String message) {
//        switch (level) {
//            case INFO:
//                dbLogger.info(message);
//                break;
//            case WARNING:
//                dbLogger.warning(message);
//                break;
//            case ERROR:
//                dbLogger.error(message);
//                break;
//            case DEBUG:
//                dbLogger.debug(message);
//                break;
//            default:
//                dbLogger.info(message); // Default to INFO if level is not recognized
//        }
//    }
    public void log(LogLevel level, String message) {
        try {
            logByLevel(level, message);
        } catch (CustomException e) {
            // Zastąpienie kodu błędu wyjątkiem
            databaseLogger.info(message); // Default to INFO if level is not recognized
        }
    }

    // Wydzielenie metody do osobnej odpowiedzialności - logowanie według poziomu
    private void logByLevel(LogLevel level, String message) throws CustomException {
        switch (level) {
            case INFO:
                databaseLogger.info(message);
                break;
            case WARNING:
                databaseLogger.warning(message);
                break;
            case ERROR:
                databaseLogger.error(message);
                break;
            case DEBUG:
                databaseLogger.debug(message);
                break;
            default:
                throw new CustomException("Unsupported log level: " + level, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public void info(String message) {
        databaseLogger.info(message);
    }

    @Override
    public void info(String format, Object... args) {
//        String formattedMessage = String.format(format, args);
        // Wydzielenie formatowania wiadomości do osobnej metody
        String formattedMessage = formatMessage(format, args);
        databaseLogger.info(formattedMessage);
    }

    @Override
    public void warning(String message) {
        databaseLogger.warning(message);
    }

    @Override
    public void warning(String format, Object... args) {
        String formattedMessage = formatMessage(format, args);
        databaseLogger.warning(formattedMessage);
    }

    @Override
    public void error(String message) {
        databaseLogger.error(message);
    }

    @Override
    public void error(String format, Object... args) {
        String formattedMessage = formatMessage(format, args);
        databaseLogger.error(formattedMessage);
    }

    // Wydzielenie wspólnej funkcjonalności formatowania wiadomości
    // T9 jedna rola funkcji
    private String formatMessage(String format, Object... args) {
        return String.format(format, args);
    }

    @Override
    public void debug(String message) {
        databaseLogger.debug(message);
    }

    @Override
    public void exception(String message) {
        databaseLogger.exception(message, new Exception(message));
    }

    @Override
    public void close() {
        databaseLogger.close();
    }
}