package tomasz.test.services;

import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;

// t7 zasady2: Interfejs do przywracania stanu posta - pozwala na różne sposoby przywracania stanu
public interface StateRestorer {
  /**
   * Przywraca stan posta na podstawie obiektu memento
   * 
   * @param post    Post, którego stan ma zostać przywrócony
   * @param memento Obiekt memento zawierający stan do przywrócenia
   */
  void restoreState(Post post, PostMemento memento);
}
// end t7 zasady2
