package tomasz.test.loggers;

import tomasz.test.loggers.adapters.ConsoleLoggerAdapter;
import tomasz.test.loggers.adapters.DatabaseLoggerAdapter;
import tomasz.test.loggers.interfaces.ILogger;

//start L2 Adapter 4
//Fabryka tworząca odpowiednie loggery w zależności od konfiguracji
public class LoggerFactory {
  public enum LoggerType {
    DATABASE, CONSOLE
  }

  private static LoggerType defaultLoggerType = LoggerType.DATABASE;

  public static void setDefaultLoggerType(LoggerType type) {
    defaultLoggerType = type;
  }

  public static ILogger getLogger() {
    return getLogger(defaultLoggerType);
  }

  public static ILogger getLogger(LoggerType type) {
    switch (type) {
      case CONSOLE:
        return new ConsoleLoggerAdapter();
      case DATABASE:
      default:
        return new DatabaseLoggerAdapter();
    }
  }
}
// Koniec, L2 Adapter 4
