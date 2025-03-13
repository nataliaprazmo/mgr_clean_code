package tomasz.test.loggers.interfaces;

//start L2 Adapter 1
//Standardowy interfejs logowania używany przez klientów
public interface ILogger {
  void info(String message);

  void warning(String message);

  void error(String message);

  void debug(String message);

  void exception(String message, Exception exception);
}
// Koniec, L2 Adapter 1
