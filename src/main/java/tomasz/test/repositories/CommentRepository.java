package tomasz.test.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tomasz.test.models.comments.Comment;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostId(Long postId);
}
