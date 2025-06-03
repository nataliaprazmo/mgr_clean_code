package tomasz.test.storage;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

//t8 zasady2 - Implementacja przechowywania danych w pamięci (DIP)
/**
 * Implementacja usługi przechowywania danych w pamięci
 * Implementacja zasady odwracania zależności (DIP)
 */
@Component
public class InMemoryStorageService<K, V> extends AbstractStorageService<K, V> {

  private final Map<K, V> storage = new HashMap<>();

  // usage t8 zasady2 - Implementacja metod abstrakcyjnych dla przechowywania w
  // pamięci
  @Override
  protected void storeData(K key, V value) {
    storage.put(key, value);
  }

  @Override
  protected Optional<V> retrieveData(K key) {
    return Optional.ofNullable(storage.get(key));
  }

  @Override
  protected boolean checkExists(K key) {
    return storage.containsKey(key);
  }

  @Override
  protected void removeData(K key) {
    storage.remove(key);
  }
  // end t8 zasady2
}
// end t8 zasady2
