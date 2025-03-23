package tomasz.test.repositories.postRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tomasz.test.models.Post;

import java.util.List;
import java.util.Optional;
@Repository
public interface PostRepository extends JpaRepository<Post, Long>{
    List<Post> findByCategoryId(Long categoryId);
    List<Post> findAll();
    Optional<Post> findById(Long postId);
}
