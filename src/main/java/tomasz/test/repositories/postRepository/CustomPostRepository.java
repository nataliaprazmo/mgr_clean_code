package tomasz.test.repositories.postRepository;

import tomasz.test.models.Post;

import java.sql.Savepoint;
import java.util.List;
import java.util.Optional;

public interface CustomPostRepository  {
    List<Post> findByCategoryId(Long categoryId);
    List<Post> findAll();
    Optional<Post> findById(Long postId);
    Post save(Post post);
}