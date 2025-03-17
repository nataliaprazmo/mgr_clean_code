package tomasz.test.services;

import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentReply;

import java.util.List;

public interface CommentService {
    Comment findById(Long id);

    Comment save(Long postId, Comment comment);

    void deleteById(Long commentId);

    List<Comment> findByPost(Long postId);

    CommentReply addReply(Long commentId, CommentReply reply);

    CommentReply findReplyById(Long commentId, Long replyId);

    void removeReply(Long commentId, CommentReply reply);
}
