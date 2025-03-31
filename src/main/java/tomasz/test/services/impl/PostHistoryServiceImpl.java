package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.services.PostHistoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;
import tomasz.test.services.TagUpdateService;

import java.util.*;
import java.util.stream.Collectors;

// start L4 Memento 2
@Service
@RequiredArgsConstructor
public class PostHistoryServiceImpl implements PostHistoryService {
    private final PostService postService;
    private final TagService tagService;
    private final TagUpdateService tagUpdateService;

    // Mapa przechowująca historię wersji postów (w praktyce powinno być zapisywane
    // w bazie danych)
    private final Map<Long, List<PostMemento>> postHistory = new HashMap<>();

    @Override
    public void saveState(Post post, String username) {
        Long postId = post.getId();

        // Pobierz nazwy tagów dla posta
        Set<String> tagNames = post.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        // Utwórz obiekt memento
        PostMemento memento = new PostMemento(
                postId,
                post.getTitle(),
                post.getContent(),
                post.getCategory(),
                tagNames,
                post.getStatus(),
                username);

        // Dodaj do historii
        postHistory.computeIfAbsent(postId, k -> new ArrayList<>()).add(memento);
    }

    @Override
    public boolean restoreState(Post post, int versionIndex) {
        Long postId = post.getId();
        List<PostMemento> history = postHistory.get(postId);

        if (history == null || versionIndex < 0 || versionIndex >= history.size()) {
            return false;
        }

        PostMemento memento = history.get(versionIndex);

        // Przywróć stan posta
        post.setTitle(memento.getTitle());
        post.setContent(memento.getContent());
        post.setCategory(memento.getCategory());
        post.setStatus(memento.getStatus());

        // Zapisz zmiany
        postService.save(post);

        // Aktualizuj tagi
        tagUpdateService.handleTagsUpdate(postId, memento.getTagNames());

        return true;
    }

    @Override
    public List<PostMemento> getHistory(Long postId) {
        return postHistory.getOrDefault(postId, List.of());
    }

    @Override
    public PostMemento getVersion(Long postId, int versionIndex) {
        List<PostMemento> history = postHistory.get(postId);

        if (history == null || versionIndex < 0 || versionIndex >= history.size()) {
            return null;
        }

        return history.get(versionIndex);
    }

    @Override
    public void clearHistory(Long postId) {
        postHistory.remove(postId);
    }
}
// Koniec, L4 Memento 2
