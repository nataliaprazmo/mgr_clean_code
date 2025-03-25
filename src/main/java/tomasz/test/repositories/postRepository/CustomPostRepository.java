package tomasz.test.repositories.postRepository;

import tomasz.test.models.post.Post;

import java.util.List;
import java.util.Optional;

public interface CustomPostRepository {
    List<Post> findByCategoryId(Long categoryId);

    List<Post> findAll();

    void save(Post post);

    Optional<Post> findById(Long postId);
}