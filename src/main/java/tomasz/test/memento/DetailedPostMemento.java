package tomasz.test.memento;

import lombok.Getter;
import tomasz.test.models.category.Category;
import tomasz.test.models.enums.PostStatus;

import java.time.LocalDateTime;
import java.util.Set;

//t8 zasady1 - Extended memento class with additional details
@Getter
public class DetailedPostMemento extends PostMemento {
    private final LocalDateTime timestamp;
    private final int commentCount;
    private final String diffContent;

    public DetailedPostMemento(
            Long postId,
            String title,
            String content,
            Category category,
            Set<String> tagNames,
            PostStatus status,
            String username,
            LocalDateTime timestamp,
            int commentCount,
            String diffContent) {
        super(postId, title, content, category, tagNames, status, username);
        this.timestamp = timestamp;
        this.commentCount = commentCount;
        this.diffContent = diffContent;
    }
}
// end t8 zasady1
