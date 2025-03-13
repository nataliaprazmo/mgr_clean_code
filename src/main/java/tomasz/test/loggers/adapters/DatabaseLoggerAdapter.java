package tomasz.test.loggers.adapters;

import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.interfaces.ILogger;

//start L2 Adapter 2
//Adapter przekierowujący wywołania standardowego interfejsu do istniejącego DatabaseLoggera
public class DatabaseLoggerAdapter implements ILogger {
  private final DatabaseLogger databaseLogger;

  public DatabaseLoggerAdapter() {
    this.databaseLogger = DatabaseLogger.getInstance();
  }

  @Override
  public void info(String message) {
    databaseLogger.info(message);
  }

  @Override
  public void warning(String message) {
    databaseLogger.warning(message);
  }

  @Override
  public void error(String message) {
    databaseLogger.error(message);
  }

  @Override
  public void debug(String message) {
    databaseLogger.debug(message);
  }

  @Override
  public void exception(String message, Exception exception) {
    databaseLogger.exception(message, exception);
  }
}
// Koniec, L2 Adapter 2
