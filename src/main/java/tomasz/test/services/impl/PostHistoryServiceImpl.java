package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.memento.PostMemento;
import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;
import tomasz.test.services.PostHistoryService;
import tomasz.test.services.PostService;
import tomasz.test.services.TagUpdateService;

import java.util.*;
import java.util.stream.Collectors;

//t8 zasady1 - Base post history service with LSP support
@Service
@RequiredArgsConstructor
public class PostHistoryServiceImpl implements PostHistoryService {
    protected final PostService postService;
    protected final TagUpdateService tagUpdateService;

    // Mapa przechowująca historię wersji postów (w praktyce powinno być zapisywane
    // w bazie danych)
    protected final Map<Long, List<PostMemento>> postHistory = new HashMap<>();

    @Override
    public void saveState(Post post, String username) {
        Long postId = post.getId();

        // Pobierz nazwy tagów dla posta
        Set<String> tagNames = post.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        // usage t8 zasady
        // Create memento using template method
        PostMemento memento = createMemento(post, tagNames, username);
        // end t8 zasady

        // Dodaj do historii
        // usage t8 zasady
        saveMemento(postId, memento);
        // end t8 zasady
    }

    // usage t8 zasady
    // Template methods for customization in subclasses
    protected PostMemento createMemento(Post post, Set<String> tagNames, String username) {
        return new PostMemento(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCategory(),
                tagNames,
                post.getStatus(),
                username);
    }

    protected void saveMemento(Long postId, PostMemento memento) {
        postHistory.computeIfAbsent(postId, k -> new ArrayList<>()).add(memento);
    }
    // end t8 zasady

    @Override
    public boolean restoreState(Post post, int versionIndex) {
        Long postId = post.getId();
        List<PostMemento> history = getHistoryForPost(postId);

        if (history == null || versionIndex < 0 || versionIndex >= history.size()) {
            return false;
        }

        // usage t8 zasady
        PostMemento memento = loadMemento(history, versionIndex);
        if (memento == null) {
            return false;
        }
        // end t8 zasady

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

    // usage t8 zasady
    protected List<PostMemento> getHistoryForPost(Long postId) {
        return postHistory.get(postId);
    }

    protected PostMemento loadMemento(List<PostMemento> history, int versionIndex) {
        return history.get(versionIndex);
    }
    // end t8 zasady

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
