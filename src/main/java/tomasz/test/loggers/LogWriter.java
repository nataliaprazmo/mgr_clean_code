package tomasz.test.loggers;

//t8 zasady3 - Segregowany interfejs odpowiedzialny tylko za operacje zapisu logów
/**
 * Interfejs odpowiedzialny tylko za operacje zapisywania logów
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface LogWriter {
  /**
   * Zapisuje wiadomość z określonym poziomem logowania
   */
  void log(LogLevel level, String message);

  /**
   * Zapisuje wiadomość informacyjną
   */
  void info(String message);

  /**
   * Zapisuje ostrzeżenie
   */
  void warning(String message);

  /**
   * Zapisuje błąd
   */
  void error(String message);

  /**
   * Zapisuje komunikat debugowania
   */
  void debug(String message);

  /**
   * Zapisuje informacje o wyjątku
   */
  void exception(String message, Exception exception);
}
// end t8 zasady3
