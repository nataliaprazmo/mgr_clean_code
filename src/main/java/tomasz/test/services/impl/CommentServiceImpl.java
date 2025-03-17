package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.Post;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;
import tomasz.test.models.comments.CommentReply;
import tomasz.test.repositories.CommentRepository;
import tomasz.test.repositories.PostRepository;
import tomasz.test.services.CommentService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    @Override
    public Comment findById(Long id) {
        return commentRepository.findById(id).orElseThrow(() -> new RuntimeException("Comment not found"));
    }

    @Override
    @Transactional
    public Comment save(Long postId, Comment comment) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        comment.setPost(post);
        return commentRepository.save(comment);
    }

    @Override
    @Transactional
    public void deleteById(Long commentId) {
        commentRepository.deleteById(commentId);
    }

    @Override
    public List<Comment> findByPost(Long postId) {
        return commentRepository.findByPostId(postId);
    }

    @Override
    @Transactional
    public CommentReply addReply(Long commentId, CommentReply reply) {
        Comment parentComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        parentComment.addReply(reply);
        commentRepository.save(parentComment);
        return reply;
    }

    @Override
    public CommentReply findReplyById(Long commentId, Long replyId) {
        Comment parentComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        CommentComponent replyComponent = parentComment.getReplies().stream()
                .filter(reply -> reply.getId().equals(replyId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Reply not found"));

        if (replyComponent instanceof CommentReply) {
            return (CommentReply) replyComponent;
        } else {
            throw new RuntimeException("The found reply is not a CommentReply");
        }
    }

    @Override
    @Transactional
    public void removeReply(Long commentId, CommentReply reply) {
        Comment parentComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        parentComment.removeReply(reply);
        commentRepository.save(parentComment);
    }
}
