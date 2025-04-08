package tomasz.test.memento;

import lombok.Getter;
import tomasz.test.models.category.Category;
import tomasz.test.models.enums.PostStatus;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// start L4 memento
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
    private final PostStatus status;
    private final LocalDateTime savedAt;
    private final String savedBy;

    public PostMemento(Long postId, String title, String content, Category category, Set<String> tagNames,
                       PostStatus status, String savedBy) {
        this.postId = postId;
        this.title = title;
        this.content = content;
        this.category = category;
        this.tagNames = new HashSet<>(tagNames);
        this.status = status;
        this.savedAt = LocalDateTime.now();
        this.savedBy = savedBy;
    }
}
