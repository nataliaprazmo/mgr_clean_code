package tomasz.test.storage;

import java.util.Optional;

//t8 zasady2 - Abstrakcja wysokiego poziomu dla usług przechowywania danych (DIP)
/**
 * Interfejs wysokiego poziomu dla usług przechowywania danych
 * Implementacja zasady odwracania zależności (DIP)
 */
public interface StorageService<K, V> {
  // usage t8 zasady2 - Podstawowe operacje przechowywania wyabstrahowane od
  // implementacji
  void store(K key, V value);

  Optional<V> retrieve(K key);

  boolean exists(K key);

  void remove(K key);
  // end t8 zasady2
}
// end t8 zasady2
