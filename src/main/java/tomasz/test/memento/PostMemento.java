package tomasz.test.memento;

import lombok.Getter;
import tomasz.test.models.Category;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Memento - przechowuje stan obiektu Post
 */
@Getter
public class PostMemento {
    private final Long postId;
    private final String title;
    private final String content;
    private final Category category;
    private final Set<String> tagNames;
    private final LocalDateTime savedAt;
    private final String savedBy;

    public PostMemento(Long postId, String title, String content, Category category, Set<String> tagNames,
                       String savedBy) {
        this.postId = postId;
        this.title = title;
        this.content = content;
        this.category = category;
        this.tagNames = new HashSet<>(tagNames);
        this.savedAt = LocalDateTime.now();
        this.savedBy = savedBy;
    }
}
