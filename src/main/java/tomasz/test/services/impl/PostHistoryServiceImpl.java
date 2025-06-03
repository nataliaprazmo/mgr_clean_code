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

//t8 zasady1 - Base post history service with LSP support
@Service
@RequiredArgsConstructor
public class PostHistoryServiceImpl implements PostHistoryService {

    // t7 zasady2: Zależność od abstrakcji zamiast od konkretnych implementacji
    private final MementoManager mementoManager;
    private final MementoCreator mementoCreator;
    private final StateRestorer stateRestorer;
    // end t7 zasady2

    // Mapa przechowująca historię wersji postów (w praktyce powinno być zapisywane w bazie danych)
    protected final Map<Long, List<PostMemento>> postHistory = new HashMap<>();

    // t7 zasady3: Mapa konfiguracji sterującej zachowaniem historii postów
    private final Map<String, Object> historyConfig = new HashMap<>();

    // t7 zasady3: Inicjalizacja domyślnych ustawień konfiguracji
    {
        // Maksymalna liczba wersji historii per post
        historyConfig.put("maxVersions", 20);
        // Czy automatycznie usuwać najstarsze wersje po przekroczeniu limitu
        historyConfig.put("autoCleanup", Boolean.TRUE);
        // Lista pól, które należy uwzględnić w historii
        historyConfig.put("trackedFields", Arrays.asList("title", "content", "category", "status", "tags"));
        // Format timestamp dla wersji (opcje: "iso", "simple", "epoch")
        historyConfig.put("timestampFormat", "iso");
        // Limit długości zawartości w historii (0 = bez limitu)
        historyConfig.put("contentMaxLength", 10000);
    }

    @Override
    public void saveState(Post post, String username) {
        // t7 zasady2: Delegacja tworzenia memento do abstrakcji
        PostMemento memento = mementoCreator.createMemento(post, username);
        // end t7 zasady2
        Long postId = post.getId();

        // Dodaj do historii
        saveMemento(postId, memento);

        // Delegacja odpowiedzialności do MementoManager
        mementoManager.addMemento(memento);

        // t7 zasady3: Automatyczne czyszczenie historii zgodnie z konfiguracją
        if (Boolean.TRUE.equals(historyConfig.get("autoCleanup"))) {
            cleanupHistoryIfNeeded(postId);
        }
    }

    protected PostMemento createMemento(Post post, Set<String> tagNames, String username) {
        List<String> trackedFields = (List<String>) historyConfig.get("trackedFields");

        return new PostMemento(
                post.getId(),
                trackedFields.contains("title") ? post.getTitle() : null,
                trackedFields.contains("content") ? limitContentLength(post.getContent()) : null,
                trackedFields.contains("category") ? post.getCategory() : null,
                trackedFields.contains("tags") ? tagNames : null,
                trackedFields.contains("status") ? post.getStatus() : null,
                username);
    }

    protected void saveMemento(Long postId, PostMemento memento) {
        postHistory.computeIfAbsent(postId, k -> new ArrayList<>()).add(memento);
    }

    private String limitContentLength(String content) {
        Integer maxLength = (Integer) historyConfig.get("contentMaxLength");
        if (maxLength > 0 && content != null && content.length() > maxLength) {
            return content.substring(0, maxLength);
        }
        return content;
    }

    private void cleanupHistoryIfNeeded(Long postId) {
        int maxVersions = (Integer) historyConfig.get("maxVersions");
        List<PostMemento> history = mementoManager.getMementos(postId);

        if (history.size() > maxVersions) {
            mementoManager.clearMementos(postId);
            List<PostMemento> latestVersions = history.subList(history.size() - maxVersions, history.size());
            for (PostMemento m : latestVersions) {
                mementoManager.addMemento(m);
            }
        }
    }

    @Override
    public boolean restoreState(Post post, int versionIndex) {
        Long postId = post.getId();
        List<PostMemento> history = getHistoryForPost(postId);
        PostMemento memento = loadMemento(history, versionIndex);

        if (memento == null) {
            return false;
        }

        // t7 zasady2: Delegacja przywracania stanu do abstrakcji
        stateRestorer.restoreState(post, memento);
        return true;
    }

    protected List<PostMemento> getHistoryForPost(Long postId) {
        return postHistory.get(postId);
    }

    protected PostMemento loadMemento(List<PostMemento> history, int versionIndex) {
        if (history == null || versionIndex < 0 || versionIndex >= history.size()) {
            return null;
        }
        return history.get(versionIndex);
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

    public void setHistoryConfig(String key, Object value) {
        historyConfig.put(key, value);
    }

    public Object getHistoryConfig(String key) {
        return historyConfig.get(key);
    }
}