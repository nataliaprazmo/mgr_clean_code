package tomasz.test.models.comments;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tomasz.test.models.user.User;
import tomasz.test.visitor.CommentVisitor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

// start L2 composite comment component
@Entity
@Getter
@Setter
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "comment_type", discriminatorType = DiscriminatorType.STRING)
public abstract class CommentComponent {
    public static final String TYPE_COMMENT = "COMMENT";
    public static final String TYPE_REPLY = "REPLY";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    private LocalDateTime createdAt;

    // needed for L5 visitor
    private LocalDateTime editedAt;

    private boolean edited = false;

    public abstract void display();

    public void add(CommentComponent component) {
        throw new UnsupportedOperationException("Cannot add to this component type");
    }

    public void remove(CommentComponent component) {
        throw new UnsupportedOperationException("Cannot remove from this component type");
    }

    public List<CommentComponent> getChildren() {
        return Collections.emptyList();
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    // L5 visitor
    public abstract void accept(CommentVisitor visitor);
}
