package tomasz.test.repositories.postRepository;

import lombok.AllArgsConstructor;
import tomasz.test.models.Post;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class PostRepositoryImpl implements CustomPostRepository {

    PostRepository postRepository;

    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        return postRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<Post> findAll() {
        return postRepository.findAll();
    }

    @Override
    public Optional<Post> findById(Long postId) {
        return postRepository.findById(postId);
    }

    @Override
    public Post save(Post post) {
        return postRepository.save(post);
    }
}
