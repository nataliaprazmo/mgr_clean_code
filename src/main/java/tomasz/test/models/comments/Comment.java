package tomasz.test.models.comments;

import jakarta.persistence.*;
import lombok.*;
import tomasz.test.models.Post;

import java.util.ArrayList;
import java.util.List;

// L2 composite
// composite
@Entity
@Getter
@Setter
@DiscriminatorValue("COMMENT")
public class Comment extends CommentComponent {
    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommentComponent> replies = new ArrayList<>();

    // Add a reply
    public void addReply(CommentComponent reply) {
        replies.add(reply);
        reply.setParentComment(this);
    }

    // Remove a reply
    public void removeReply(CommentComponent reply) {
        replies.remove(reply);
        reply.setParentComment(null);
    }

    @Override
    public void display() {
        System.out.println("Comment: " + getContent());
        for (CommentComponent reply : replies) {
            reply.display(); // Recursively display replies
        }
    }
}
