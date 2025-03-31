package tomasz.test.repositories.postRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tomasz.test.models.post.Post;
import tomasz.test.models.post.PostStatus;
import tomasz.test.models.user.User;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("SELECT p FROM Post p WHERE p.category.id = :categoryId AND p.status = tomasz.test.models.post.PostStatus.PUBLISHED")
    List<Post> findByCategoryId(@Param("categoryId") Long categoryId);

    @Override
    @Query("SELECT p FROM Post p WHERE p.status = tomasz.test.models.post.PostStatus.PUBLISHED")
    List<Post> findAll();

    List<Post> findAllByAuthor(User author);

    List<Post> findByAuthorAndStatus(User user, PostStatus status);
}