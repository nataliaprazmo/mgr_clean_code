package tomasz.test.adapters;

import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.Logger;
import tomasz.test.loggers.LogLevel;

// start L2 adapter
public class LoggerAdapter implements Logger {
    DatabaseLogger dbLogger;

    public LoggerAdapter(DatabaseLogger dbLogger) {
        this.dbLogger = dbLogger;
    }

    @Override
    public void log(LogLevel level, String message) {
        switch (level) {
            case INFO:
                dbLogger.info(message);
                break;
            case WARNING:
                dbLogger.warning(message);
                break;
            case ERROR:
                dbLogger.error(message);
                break;
            case DEBUG:
                dbLogger.debug(message);
                break;
            default:
                dbLogger.info(message); // Default to INFO if level is not recognized
        }
    }

    @Override
    public void info(String message) {
        dbLogger.info(message);
    }

    @Override
    public void info(String format, Object... args) {
        String formattedMessage = String.format(format, args);
        dbLogger.info(formattedMessage);
    }

    @Override
    public void warning(String message) {
        dbLogger.warning(message);
    }

    @Override
    public void warning(String format, Object... args) {
        String formattedMessage = String.format(format, args);
        dbLogger.warning(formattedMessage);
    }

    @Override
    public void error(String message) {
        dbLogger.error(message);
    }

    @Override
    public void error(String format, Object... args) {
        String formattedMessage = String.format(format, args);
        dbLogger.info(formattedMessage);
    }

    @Override
    public void debug(String message) {
        dbLogger.debug(message);
    }

    @Override
    public void exception(String message) {
        dbLogger.error(message);
    }

    @Override
    public void close() {
        dbLogger.close();
    }
}