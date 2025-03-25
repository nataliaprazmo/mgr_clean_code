package tomasz.test.services;

import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;

import java.util.List;

/**
 * Caretaker - zarządza historią stanów obiektów Post
 */
public interface PostHistoryService {

    // Zapisuje aktualny stan posta
    // start L4 Memento 1
    void saveState(Post post, String username);

    // Przywraca poprzedni stan posta
    boolean restoreState(Post post, int versionIndex);

    // Pobiera historię wersji dla posta
    List<PostMemento> getHistory(Long postId);

    // Pobiera konkretną wersję
    PostMemento getVersion(Long postId, int versionIndex);

    // Usuwa historię dla posta
    void clearHistory(Long postId);
    // Koniec, L4 Memento 1
}
