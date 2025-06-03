package tomasz.test.services;

import tomasz.test.memento.PostMemento;

import java.util.List;

// t7 zasady1: Interfejs dla serwisu zarządzającego obiektami memento
public interface MementoManager {

  /**
   * Dodaje nowy obiekt memento do historii
   * 
   * @param memento Obiekt memento do zapisania
   */
  void addMemento(PostMemento memento);

  /**
   * Pobiera listę obiektów memento dla danego posta
   * 
   * @param postId ID posta
   * @return Lista obiektów memento
   */
  List<PostMemento> getMementos(Long postId);

  /**
   * Pobiera konkretną wersję memento dla danego posta
   * 
   * @param postId       ID posta
   * @param versionIndex Indeks wersji
   * @return Obiekt memento lub null jeśli nie istnieje
   */
  PostMemento getMemento(Long postId, int versionIndex);

  /**
   * Usuwa całą historię dla danego posta
   * 
   * @param postId ID posta
   */
  void clearMementos(Long postId);
}
// end t7 zasady1
