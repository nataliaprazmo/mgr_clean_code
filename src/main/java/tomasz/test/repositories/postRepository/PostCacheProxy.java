package tomasz.test.repositories.postRepository;

import tomasz.test.models.Post;

import java.util.HashMap;
import java.util.List;
// start L3 proxy
public class PostCacheProxy implements CustomPostRepository{
    private PostRepository postRepository;
    private final HashMap<Long, Post> postCache = new HashMap<>();
    private final HashMap<Long, List<Post>> categoryCache = new HashMap<>();

    public PostCacheProxy(PostRepository postRepository) {
        this.postRepository = postRepository;
        List<Post> posts = postRepository.findAll();
        posts.forEach(post -> postCache.put(post.getId(), post));
    }

    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        if (categoryCache.containsKey(categoryId)) {
            return categoryCache.get(categoryId);
        }

        List<Post> posts = postRepository.findByCategoryId(categoryId);
        categoryCache.put(categoryId, posts);
        posts.forEach(post -> postCache.put(post.getId(), post));

        return posts;
    }

    public void invalidateCategoryCache(Long categoryId) {
        categoryCache.remove(categoryId);
    }

    public void invalidateAllCaches() {
        postCache.clear();
        categoryCache.clear();

        List<Post> posts = postRepository.findAll();
        posts.forEach(post -> postCache.put(post.getId(), post));
    }

    public Post findById(Long postId) {
        if (postCache.containsKey(postId)) {
            return postCache.get(postId);
        }

        Post post = postRepository.findById(postId).orElse(null);

        if (post != null) {
            postCache.put(postId, post);
        }

        return post;
    }
}
