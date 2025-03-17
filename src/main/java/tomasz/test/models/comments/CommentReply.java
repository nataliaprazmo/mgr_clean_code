package tomasz.test.models.comments;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

// L2 composite
// leaf
@Entity
@DiscriminatorValue("REPLY")
public class CommentReply extends CommentComponent {
    @Override
    public void display() {
        System.out.println("Reply: " + getContent());
    }
}
