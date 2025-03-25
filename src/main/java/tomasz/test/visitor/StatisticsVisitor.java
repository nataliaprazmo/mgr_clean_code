package tomasz.test.visitor;

import lombok.Getter;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentReply;

// start L5 visitor
@Getter
public class StatisticsVisitor implements CommentVisitor {
    private int commentCount = 0;
    private int replyCount = 0;

    @Override
    public void visit(Comment comment) {
        commentCount++;
    }

    @Override
    public void visit(CommentReply reply) {
        replyCount++;
    }

    public int getTotalCount() {
        return commentCount + replyCount;
    }
}
