package tomasz.test.loggers;

import tomasz.test.models.logEntry.LogEntry;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za operacje odczytu logów
/**
 * Interfejs odpowiedzialny tylko za operacje odczytu logów
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface LogReader {
  /**
   * Pobiera logi jako zestaw
   */
  Set<LogEntry> getLogsAsSet() throws SQLException;

  /**
   * Pobiera logi dla określonego poziomu logowania
   */
  List<LogEntry> getLogsByLevel(LogLevel level) throws SQLException;

  /**
   * Pobiera logi z określonego przedziału czasu
   */
  List<LogEntry> getLogsByTimeRange(java.util.Date from, java.util.Date to) throws SQLException;
}
// end t8 zasady3
