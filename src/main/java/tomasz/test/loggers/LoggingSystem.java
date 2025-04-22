package tomasz.test.loggers;

import tomasz.test.models.logEntry.LogEntry;
import java.sql.SQLException;
import java.util.Set;

//t8 zasady2 - Abstrakcja wysokiego poziomu dla systemów logowania (DIP)
/**
 * Interfejs wysokiego poziomu dla systemów logowania
 * Implementacja zasady odwracania zależności (DIP)
 */
public interface LoggingSystem {
  // usage t8 zasady2 - Podstawowe operacje logowania wyabstrahowane od szczegółów
  // implementacyjnych
  void log(LogLevel level, String message);

  void info(String message);

  void warning(String message);

  void error(String message);

  void debug(String message);

  void exception(String message, Exception exception);

  Set<LogEntry> getLogsAsSet() throws SQLException;

  void close();
  // end t8 zasady2
}
// end t8 zasady2
