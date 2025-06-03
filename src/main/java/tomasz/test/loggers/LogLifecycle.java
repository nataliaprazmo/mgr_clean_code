package tomasz.test.loggers;

//t8 zasady3 - Segregowany interfejs odpowiedzialny za zarządzanie cyklem życia loggera
/**
 * Interfejs odpowiedzialny za zarządzanie cyklem życia loggera
 * Implementacja zasady segregacji interfejsów (ISP)
 */
public interface LogLifecycle {
  /**
   * Inicjalizuje logger
   */
  void initialize();

  /**
   * Zamyka połączenie i zwalnia zasoby
   */
  void close();

  /**
   * Czyści logi
   */
  void clearLogs();
}
// end t8 zasady3
