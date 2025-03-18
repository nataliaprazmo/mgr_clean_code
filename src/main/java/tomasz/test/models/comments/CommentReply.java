package tomasz.test.models.comments;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

// L2 composite
// leaf
@Entity
@Getter
@Setter
@DiscriminatorValue(CommentComponent.TYPE_REPLY)
public class CommentReply extends CommentComponent {
    @Override
    public void display() {
        System.out.println("Reply: " + getContent());
    }
}