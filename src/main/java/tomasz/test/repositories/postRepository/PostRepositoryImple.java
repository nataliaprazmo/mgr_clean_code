package tomasz.test.repositories.postRepository;

import lombok.AllArgsConstructor;
import tomasz.test.models.post.Post;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class PostRepositoryImple implements CustomPostRepository {
    private final PostRepository postRepository;

    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        return postRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<Post> findAll() {
        return postRepository.findAll();
    }

    @Override
    public void save(Post post) {
        postRepository.save(post);
    }

    @Override
    public Optional<Post> findById(Long postId) {
        return postRepository.findById(postId);
    }

}