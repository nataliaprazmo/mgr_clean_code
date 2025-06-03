package tomasz.test.services;

import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;

// t7 zasady2: Interfejs do tworzenia obiektów memento - pozwala na rozszerzanie różnych sposobów tworzenia memento
public interface MementoCreator {
  /**
   * Tworzy obiekt memento na podstawie posta
   * 
   * @param post     Post, dla którego tworzymy memento
   * @param username Nazwa użytkownika wykonującego akcję
   * @return Utworzony obiekt memento
   */
  PostMemento createMemento(Post post, String username);
}
// end t7 zasady2
