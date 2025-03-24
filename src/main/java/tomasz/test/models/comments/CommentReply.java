package tomasz.test.models.comments;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import tomasz.test.visitor.CommentVisitor;

// start L2 composite comment leaf
@Entity
@Getter
@Setter
@DiscriminatorValue(CommentComponent.TYPE_REPLY)
public class CommentReply extends CommentComponent {
    @Override
    public void display() {
        System.out.println("Reply: " + getContent());
    }

    // L5 visitor
    @Override
    public void accept(CommentVisitor visitor) {
        visitor.visit(this);
    }
}