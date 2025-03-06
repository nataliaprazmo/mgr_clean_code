package tomasz.test.services;

import tomasz.test.models.Post;
import java.util.List;
import java.util.Optional;

public interface PostService {
    List<Post> findAll();

    Optional<Post> findById(Long id);

    Post save(Post post);

    void deleteById(Long id);

    List<Post> findByCategory(Long categoryId);

    List<Post> findRecentPosts(int limit);

    long count();
}