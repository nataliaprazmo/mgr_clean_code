package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.services.MementoManager;
import tomasz.test.services.PostHistoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagUpdateService;

import java.util.*;
import java.util.stream.Collectors;

// start L4 Memento 2
@Service
@RequiredArgsConstructor
public class PostHistoryServiceImpl implements PostHistoryService {
    private final PostService postService;
    private final TagUpdateService tagUpdateService;
    private final MementoManager mementoManager;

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
    // end t7 zasady3

    // t7 zasady1: Klasa odpowiedzialna tylko za operacje na historii postów,
    // deleguje zarządzanie memento
    @Override
    public void saveState(Post post, String username) {
        Long postId = post.getId();

        // t7 zasady3: Zbieranie tylko tych pól, które są skonfigurowane do śledzenia
        List<String> trackedFields = (List<String>) historyConfig.get("trackedFields");

        // Pobierz nazwy tagów dla posta tylko jeśli tagi są śledzone
        Set<String> tagNames = Collections.emptySet();
        if (trackedFields.contains("tags")) {
            tagNames = post.getTags().stream()
                    .map(Tag::getName)
                    .collect(Collectors.toSet());
        }

        // Utwórz obiekt memento
        PostMemento memento = new PostMemento(
                postId,
                trackedFields.contains("title") ? post.getTitle() : null,
                trackedFields.contains("content") ? limitContentLength(post.getContent()) : null,
                trackedFields.contains("category") ? post.getCategory() : null,
                trackedFields.contains("tags") ? tagNames : null,
                trackedFields.contains("status") ? post.getStatus() : null,
                username);

        // Delegacja odpowiedzialności do MementoManager
        mementoManager.addMemento(memento);

        // t7 zasady3: Automatyczne czyszczenie historii zgodnie z konfiguracją
        if (Boolean.TRUE.equals(historyConfig.get("autoCleanup"))) {
            cleanupHistoryIfNeeded(postId);
        }
    }

    // t7 zasady3: Metoda do ograniczenia długości zawartości
    private String limitContentLength(String content) {
        Integer maxLength = (Integer) historyConfig.get("contentMaxLength");
        if (maxLength > 0 && content != null && content.length() > maxLength) {
            return content.substring(0, maxLength);
        }
        return content;
    }

    // t7 zasady3: Metoda do czyszczenia historii zgodnie z konfiguracją
    private void cleanupHistoryIfNeeded(Long postId) {
        int maxVersions = (Integer) historyConfig.get("maxVersions");
        List<PostMemento> history = mementoManager.getMementos(postId);

        if (history.size() > maxVersions) {
            // Jeśli to implementacja posiada tę funkcję, usuwamy najstarsze wersje
            // W przeciwnym razie czyścimy całą historię i dodajemy tylko najnowsze wersje
            mementoManager.clearMementos(postId);

            // Zapisz tylko najnowsze wersje (od najnowszej do najstarszej)
            List<PostMemento> latestVersions = history.subList(history.size() - maxVersions, history.size());
            for (PostMemento m : latestVersions) {
                mementoManager.addMemento(m);
            }
        }
    }
    // end t7 zasady3

    @Override
    public boolean restoreState(Post post, int versionIndex) {
        Long postId = post.getId();
        PostMemento memento = mementoManager.getMemento(postId, versionIndex);

        if (memento == null) {
            return false;
        }

        // t7 zasady3: Przywracanie tylko tych pól, które są skonfigurowane do śledzenia
        List<String> trackedFields = (List<String>) historyConfig.get("trackedFields");

        // Przywróć stan posta dla śledzonych pól
        if (trackedFields.contains("title") && memento.getTitle() != null) {
            post.setTitle(memento.getTitle());
        }

        if (trackedFields.contains("content") && memento.getContent() != null) {
            post.setContent(memento.getContent());
        }

        if (trackedFields.contains("category") && memento.getCategory() != null) {
            post.setCategory(memento.getCategory());
        }

        if (trackedFields.contains("status") && memento.getStatus() != null) {
            post.setStatus(memento.getStatus());
        }
        // end t7 zasady3

        // Zapisz zmiany
        postService.save(post);

        // Aktualizuj tagi tylko jeśli są śledzone
        if (trackedFields.contains("tags") && memento.getTagNames() != null) {
            tagUpdateService.handleTagsUpdate(postId, memento.getTagNames());
        }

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

    // t7 zasady3: Metody do konfiguracji zachowania historii
    public void setHistoryConfig(String key, Object value) {
        historyConfig.put(key, value);
    }

    public Object getHistoryConfig(String key) {
        return historyConfig.get(key);
    }
    // end t7 zasady3
}
// Koniec, L4 Memento 2
