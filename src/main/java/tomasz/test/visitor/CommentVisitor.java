package tomasz.test.visitor;

import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentReply;

// start L5 visitor
public interface CommentVisitor {
    void visit(Comment comment);

    void visit(CommentReply reply);
}