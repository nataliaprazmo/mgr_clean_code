package tomasz.test.repositories.postRepository;

import tomasz.test.models.post.Post;
import tomasz.test.models.post.PostCollection;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// start L3 proxy

public class PostCacheProxy implements CustomPostRepository {
    private final CustomPostRepository customPostRepository;
    private final HashMap<Long, Post> cache = new HashMap<>();

    public PostCacheProxy(CustomPostRepository customPostRepository) {
        this.customPostRepository = customPostRepository;
        List<Post> posts = customPostRepository.findAll();
        // L4 iterator usage
        PostCollection postCollection = new PostCollection(posts);
        Iterator<Post> iterator = postCollection.createIterator();
        while (iterator.hasNext()) {
            Post post = iterator.next();
            cache.put(post.getId(), post);
        }
    }

    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        List<Post> postList =  cache.values().stream()
                .filter(p -> p.getCategory().getId().equals(categoryId))
                .collect(Collectors.toList());
        if (postList.isEmpty()) {
            postList = customPostRepository.findByCategoryId(categoryId);
        }
        return postList;
    }

    @Override
    public List<Post> findAll() {
        return customPostRepository.findAll();
    }

    @Override
    public void save(Post post) {
        customPostRepository.save(post);
    }

    @Override
    public Optional<Post> findById(Long postId) {
        return customPostRepository.findById(postId);
    }

}