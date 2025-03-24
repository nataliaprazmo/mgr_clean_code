package tomasz.test.services;

import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.visitor.CommentVisitor;

import java.util.List;

public interface CommentService {
    CommentComponent findById(Long id);

    Comment findCommentById(Long id);

    CommentComponent save(Long postId, CommentComponent comment);

    void updateCommentContent(Long commentId, String content);

    void deleteById(Long commentId);

    List<CommentComponent> findByPost(Long postId);

    void addChildToComment(Long commentId, CommentComponent child);

    void removeChildFromComment(Long commentId, CommentComponent child);

    // L5 visitor
    void acceptVisitor(Long commentId, CommentVisitor visitor);

    void acceptVisitorForPost(Long postId, CommentVisitor visitor);
}
