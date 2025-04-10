package tomasz.test.services;

import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;

import java.util.Set;

// t7 zasady2: Interfejs strategii zapisywania memento
public interface MementoSaveStrategy {
    /**
     * Tworzy obiekt memento na podstawie posta
     */
    PostMemento createMemento(Post post, String username, Set<String> tagNames);
}
// end t7 zasady2
