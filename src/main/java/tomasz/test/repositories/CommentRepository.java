package tomasz.test.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tomasz.test.models.comments.Comment;
import tomasz.test.models.comments.CommentComponent;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentComponent, Long> {
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId")
    List<CommentComponent> findByPostId(@Param("postId") Long postId);

}
