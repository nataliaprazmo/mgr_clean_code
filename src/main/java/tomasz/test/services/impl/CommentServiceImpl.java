package tomasz.test.services.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.models.comment.Comment;
import tomasz.test.models.comment.CommentComponent;
import tomasz.test.models.post.Post;
import tomasz.test.repositories.comment.CommentRepository;
import tomasz.test.repositories.post.PostRepository;
import tomasz.test.services.CommentService;
import tomasz.test.visitor.CommentVisitor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentComponentRepository;
    private final PostRepository postRepository;

    @Override
    public CommentComponent findById(Long id) {
        return commentComponentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment component not found"));
    }

    @Override
    public Comment findCommentById(Long id) {
        CommentComponent component = findById(id);
        if (!(component instanceof Comment)) {
            throw new RuntimeException("The specified ID is not a Comment");
        }
        return (Comment) component;
    }

    @Override
    @Transactional
    public CommentComponent save(Long postId, CommentComponent comment) {
        if (comment instanceof Comment) {
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new RuntimeException("Post not found"));
            ((Comment) comment).setPost(post);
        }
        return commentComponentRepository.save(comment);
    }

    @Override
    @Transactional
    public void updateCommentContent(Long commentId, String content) {
        CommentComponent comment = findById(commentId);
        comment.setContent(content);
        commentComponentRepository.save(comment);
    }

    @Override
    @Transactional
    public void deleteById(Long commentId) {
        commentComponentRepository.deleteById(commentId);
    }

    @Override
    public List<CommentComponent> findByPost(Long postId) {
        return commentComponentRepository.findByPostId(postId);
    }

    @Override
    @Transactional
    public void addChildToComment(Long commentId, CommentComponent child) {
        Comment parentComment = findCommentById(commentId);
        parentComment.add(child);
        commentComponentRepository.save(parentComment);
    }

    @Override
    @Transactional
    public void removeChildFromComment(Long commentId, CommentComponent child) {
        Comment parentComment = findCommentById(commentId);
        parentComment.remove(child);
        commentComponentRepository.save(parentComment);
    }

    // usage L5 visitor
    @Override
    public void acceptVisitor(Long commentId, CommentVisitor visitor) {
        CommentComponent component = findById(commentId);
        component.accept(visitor);
    }

    @Override
    public void acceptVisitorForPost(Long postId, CommentVisitor visitor) {
        List<CommentComponent> comments = findByPost(postId);
        comments.forEach(c -> c.accept(visitor));
    }
}