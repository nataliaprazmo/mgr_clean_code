package tomasz.test.models.comments;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import tomasz.test.models.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// start L2 composite comment composite
@Entity
@Getter
@Setter
@DiscriminatorValue(CommentComponent.TYPE_COMMENT)
public class Comment extends CommentComponent {
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "parent_comment_id")
    private List<CommentComponent> replies = new ArrayList<>();

    @Override
    public void add(CommentComponent component) {
        replies.add(component);
    }

    @Override
    public void remove(CommentComponent component) {
        replies.remove(component);
    }

    @Override
    public List<CommentComponent> getChildren() {
        return Collections.unmodifiableList(replies);
    }

    @Override
    public void display() {
        System.out.println("Comment: " + getContent());
        for (CommentComponent reply : replies) {
            reply.display(); // Recursively display replies
        }
    }
}