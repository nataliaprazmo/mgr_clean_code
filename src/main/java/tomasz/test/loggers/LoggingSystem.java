package tomasz.test.loggers;

//t8 zasady3 - Zaktualizowany interfejs łączący segregowane interfejsy
/**
 * Interfejs wysokiego poziomu dla systemów logowania
 * Implementacja zasady segregacji interfejsów (ISP) i odwracania zależności
 * (DIP)
 */
public interface LoggingSystem extends LogWriter, LogReader, LogLifecycle {
  // Interfejs ten łączy funkcjonalności segregowanych interfejsów
  // Klienci mogą zależeć tylko od interfejsów, których potrzebują
}
// end t8 zasady3
