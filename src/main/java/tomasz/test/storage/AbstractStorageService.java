package tomasz.test.storage;

import java.util.Optional;

//t8 zasady2 - Abstrakcyjna implementacja usługi przechowywania danych (DIP)
/**
 * Abstrakcyjna implementacja usługi przechowywania danych
 * Implementacja zasady odwracania zależności (DIP)
 */
public abstract class AbstractStorageService<K, V> implements StorageService<K, V> {

  // usage t8 zasady2 - Metody szablonowe implementujące wspólną logikę walidacji
  @Override
  public void store(K key, V value) {
    if (key == null) {
      throw new IllegalArgumentException("Storage key cannot be null");
    }
    if (value == null) {
      throw new IllegalArgumentException("Storage value cannot be null");
    }

    storeData(key, value);
  }

  @Override
  public Optional<V> retrieve(K key) {
    if (key == null) {
      throw new IllegalArgumentException("Storage key cannot be null");
    }

    return retrieveData(key);
  }

  @Override
  public boolean exists(K key) {
    if (key == null) {
      return false;
    }

    return checkExists(key);
  }

  @Override
  public void remove(K key) {
    if (key == null) {
      return;
    }

    removeData(key);
  }
  // end t8 zasady2

  // usage t8 zasady2 - Metody abstrakcyjne do zaimplementowania przez konkretne
  // mechanizmy przechowywania
  protected abstract void storeData(K key, V value);

  protected abstract Optional<V> retrieveData(K key);

  protected abstract boolean checkExists(K key);

  protected abstract void removeData(K key);
  // end t8 zasady2
}
// end t8 zasady2
