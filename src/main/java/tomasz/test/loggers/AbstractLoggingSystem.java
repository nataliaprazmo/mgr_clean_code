package tomasz.test.loggers;

import tomasz.test.models.logEntry.LogEntry;

import java.sql.SQLException;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

//t8 zasady2 - Abstrakcyjna klasa implementująca interfejs wysokiego poziomu (DIP)
/**
 * Abstrakcyjna implementacja systemu logowania
 * Implementacja zasady odwracania zależności (DIP)
 */
public abstract class AbstractLoggingSystem implements LoggingSystem {

  // Stałe dla formatowania wyjątków
  protected static final int MAX_STACK_TRACE_DEPTH = 3;
  protected static final String STACK_TRACE_SEPARATOR = " <- ";

  // usage t8 zasady2 - Wspólna implementacja niezależna od konkretnego backendu
  // logowania
  @Override
  public void info(String message) {
    log(LogLevel.INFO, message);
  }

  @Override
  public void warning(String message) {
    log(LogLevel.WARNING, message);
  }

  @Override
  public void error(String message) {
    log(LogLevel.ERROR, message);
  }

  @Override
  public void debug(String message) {
    log(LogLevel.DEBUG, message);
  }

  @Override
  public void exception(String message, Exception exception) {
    String formattedMessage = formatExceptionMessage(message, exception);
    log(LogLevel.ERROR, formattedMessage);
  }
  // end t8 zasady2

  protected String formatExceptionMessage(String message, Exception exception) {
    StringBuilder sb = new StringBuilder();
    sb.append(message).append(": ").append(exception.getMessage());

    appendStackTraceInfo(sb, exception);

    return sb.toString();
  }

  protected void appendStackTraceInfo(StringBuilder sb, Exception exception) {
    StackTraceElement[] stackTrace = exception.getStackTrace();
    if (stackTrace.length > 0) {
      sb.append(" | Stack: ");
      appendLimitedStackTrace(sb, stackTrace);
    }
  }

  protected void appendLimitedStackTrace(StringBuilder sb, StackTraceElement[] stackTrace) {
    int traceDepth = Math.min(MAX_STACK_TRACE_DEPTH, stackTrace.length);

    for (int i = 0; i < traceDepth; i++) {
      sb.append(stackTrace[i].toString());
      if (i < traceDepth - 1) {
        sb.append(STACK_TRACE_SEPARATOR);
      }
    }
  }

  protected Date getCurrentDate() {
    return new Date();
  }

  @Override
  public Set<LogEntry> getLogsAsSet() throws SQLException {
    Set<LogEntry> logSet = new HashSet<>();
    populateLogSet(logSet);
    return logSet;
  }

  // usage t8 zasady2 - Metoda abstrakcyjna do zaimplementowania przez konkretne
  // backendy logowania
  protected abstract void populateLogSet(Set<LogEntry> logSet) throws SQLException;
  // end t8 zasady2
}
// end t8 zasady2
