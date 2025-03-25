package tomasz.test.interpreter;

import lombok.Getter;
import lombok.Setter;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;
import tomasz.test.repositories.postRepository.PostRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// start L4 interpreter context
public class Context {
    @Getter
    private final PostRepository postRepository;
    private final Map<String, List<Post>> cache = new HashMap<>();
    @Getter
    @Setter
    private Post currentPost;

    public Context(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public void addToCache(String key, List<Post> posts) {
        cache.put(key, posts);
    }

    public List<Post> getFromCache(String key) {
        return cache.get(key);
    }

    public boolean hasCache(String key) {
        return cache.containsKey(key);
    }

    //    check if expression mathes single post
    public boolean evaluateForPost(Expression expression, Post post) {
        this.currentPost = post;
        List<Post> result = expression.interpret(this);
        return result.contains(post);
    }
}
