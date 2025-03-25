package tomasz.test.loggers;

public interface Logger {

    void log(LogLevel level, String message);


    void info(String message);

    void info(String format, Object... args);

    void warning(String message);

    void warning(String message, Object... args);

    void error(String message);

    void error(String format, Object... args);

    void debug(String message);

    void exception(String message);


    void close();
}