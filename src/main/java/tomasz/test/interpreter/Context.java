package tomasz.test.interpreter;

import lombok.Getter;
import lombok.Setter;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;
import tomasz.test.repositories.post.PostRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// start L4 interpreter context
public class Context {
    @Getter
    private final PostRepository postRepository;
    // T9 wyeliminowanie magicznej liczby
    private static final int INITIAL_CACHE_CAPACITY = 16;
    //  private final Map<String, List<Post>> cache = new HashMap<>(16);
    private final Map<String, List<Post>> cache = new HashMap<>(INITIAL_CACHE_CAPACITY);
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

//    public boolean evaluateForPost(Expression expression, Post post) {
//        this.currentPost = post;
//        List<Post> result = expression.interpret(this);
//        return result.contains(post);
//    }

    // check if expression mathes single post
    // wydzielenie różnych funkcjonalności do funkcji
    public boolean evaluateForPost(Expression expression, Post post) {
        setCurrentPostForEvaluation(post);
        List<Post> result = executeExpression(expression);
        return containsPost(result, post);
    }

    // T9 jedna rola funkcji
    private void setCurrentPostForEvaluation(Post post) {
        this.currentPost = post;
    }

    // T9 jedna rola funkcji
    private List<Post> executeExpression(Expression expression) {
        return expression.interpret(this);
    }

    // T9 jedna rola funkcji
    private boolean containsPost(List<Post> posts, Post post) {
        return posts.contains(post);
    }
}
