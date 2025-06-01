package tomasz.test.interpreter.expressions.terminal;

import lombok.RequiredArgsConstructor;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;

import java.util.List;

// L4 interpreter terminal expression base class
@RequiredArgsConstructor
public abstract class BaseExpression implements Expression {
    protected final String searchValue;

//    public List<Post> interpret(Context context) {
//        // Check if we're filtering a single post
//        if (context.getCurrentPost() != null) {
//            Post post = context.getCurrentPost();
//            boolean matches = matchesPost(post);
//            return matches ? List.of(post) : List.of();
//        }
//
//        // Try to retrieve from cache
//        String cacheKey = getCacheKey();
//        if (context.hasCache(cacheKey)) {
//            return context.getFromCache(cacheKey);
//        }
//
//        // Filter all posts
//        List<Post> allPosts = context.getPostRepository().findAll();
//        List<Post> result = allPosts.stream()
//                .filter(this::matchesPost)
//                .toList();
//
//        context.addToCache(cacheKey, result);
//        return result;
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public List<Post> interpret(Context context) {
        if (isEvaluatingSinglePost(context)) {
            return interpretSinglePost(context);
        }

        String cacheKey = getCacheKey();
        if (context.hasCache(cacheKey)) {
            return retrieveFromCache(context, cacheKey);
        }

        return filterAndCachePosts(context, cacheKey);
    }

    // T9 jedna rola funkcji
    private boolean isEvaluatingSinglePost(Context context) {
        return context.getCurrentPost() != null;
    }

    // T9 jedna rola funkcji
    private List<Post> interpretSinglePost(Context context) {
        Post post = context.getCurrentPost();
        return matchesPost(post) ? List.of(post) : List.of();
    }

    // T9 jedna rola funkcji
    private List<Post> retrieveFromCache(Context context, String cacheKey) {
        return context.getFromCache(cacheKey);
    }

    // T9 jedna rola funkcji
    private List<Post> filterAndCachePosts(Context context, String cacheKey) {
        List<Post> allPosts = context.getPostRepository().findAll();
        List<Post> result = filterMatchingPosts(allPosts);

        cacheResults(context, cacheKey, result);
        return result;
    }

    // T9 jedna rola funkcji
    private List<Post> filterMatchingPosts(List<Post> posts) {
        return posts.stream()
                .filter(this::matchesPost)
                .toList();
    }

    // T9 jedna rola funkcji
    private void cacheResults(Context context, String cacheKey, List<Post> result) {
        context.addToCache(cacheKey, result);
    }

    protected abstract String getCacheKey();

    protected abstract boolean matchesPost(Post post);
}