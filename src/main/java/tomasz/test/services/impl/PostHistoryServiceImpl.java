package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.services.MementoCreator;
import tomasz.test.services.MementoManager;
import tomasz.test.services.PostHistoryService;
import tomasz.test.services.StateRestorer;

import java.util.*;

// start L4 Memento 2
@Service
@RequiredArgsConstructor
public class PostHistoryServiceImpl implements PostHistoryService {

    // t7 zasady2: Zależność od abstrakcji zamiast od konkretnych implementacji
    private final MementoManager mementoManager;
    private final MementoCreator mementoCreator;
    private final StateRestorer stateRestorer;
    // end t7 zasady2

    // t7 zasady1: Klasa odpowiedzialna tylko za operacje na historii postów,
    // deleguje zarządzanie memento
    @Override
    public void saveState(Post post, String username) {
        // t7 zasady2: Delegacja tworzenia memento do abstrakcji
        PostMemento memento = mementoCreator.createMemento(post, username);
        // end t7 zasady2

        // Delegacja odpowiedzialności do MementoManager
        mementoManager.addMemento(memento);
    }

    @Override
    public boolean restoreState(Post post, int versionIndex) {
        Long postId = post.getId();
        PostMemento memento = mementoManager.getMemento(postId, versionIndex);

        if (memento == null) {
            return false;
        }

        // t7 zasady2: Delegacja przywracania stanu do abstrakcji
        stateRestorer.restoreState(post, memento);
        // end t7 zasady2

        return true;
    }

    @Override
    public List<PostMemento> getHistory(Long postId) {
        return mementoManager.getMementos(postId);
    }

    @Override
    public PostMemento getVersion(Long postId, int versionIndex) {
        return mementoManager.getMemento(postId, versionIndex);
    }

    @Override
    public void clearHistory(Long postId) {
        mementoManager.clearMementos(postId);
    }
    // end t7 zasady1
}
// Koniec, L4 Memento 2
