package tomasz.test.visitor;

import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentReply;

// start L5 visitor
public interface CommentVisitor {
    void visit(Comment comment);

    void visit(CommentReply reply);
}