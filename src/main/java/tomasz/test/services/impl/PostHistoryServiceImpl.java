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

    // t7 zasady1: Klasa odpowiedzialna tylko za operacje na historii postów,
    // deleguje zarządzanie memento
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
