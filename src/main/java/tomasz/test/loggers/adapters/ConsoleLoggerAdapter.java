package tomasz.test.loggers.adapters;

import tomasz.test.loggers.interfaces.ILogger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//start L2 Adapter 3
//Alternatywna implementacja interfejsu ILogger zapisująca do konsoli
public class ConsoleLoggerAdapter implements ILogger {
  private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private String formatMessage(String level, String message) {
    return String.format("%s [%s] %s",
        LocalDateTime.now().format(formatter), level, message);
  }

  @Override
  public void info(String message) {
    System.out.println(formatMessage("INFO", message));
  }

  @Override
  public void warning(String message) {
    System.out.println(formatMessage("WARNING", message));
  }

  @Override
  public void error(String message) {
    System.err.println(formatMessage("ERROR", message));
  }

  @Override
  public void debug(String message) {
    System.out.println(formatMessage("DEBUG", message));
  }

  @Override
  public void exception(String message, Exception exception) {
    System.err.println(formatMessage("EXCEPTION", message + ": " + exception.getMessage()));
    exception.printStackTrace(System.err);
  }
}
// Koniec, L2 Adapter 3
