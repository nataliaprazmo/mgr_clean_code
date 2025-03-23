package tomasz.test.repositories.postRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tomasz.test.models.Post;

import java.util.List;

public class PostRepositoryImpl implements CustomPostRepository {

    PostRepository postRepository;
    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        return postRepository.findByCategoryId(categoryId);
    }
}
