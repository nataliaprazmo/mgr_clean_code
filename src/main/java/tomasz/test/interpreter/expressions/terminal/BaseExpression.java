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

    @Override
    public List<Post> interpret(Context context) {
        // Check if we're filtering a single post
        if (context.getCurrentPost() != null) {
            Post post = context.getCurrentPost();
            boolean matches = matchesPost(post);
            return matches ? List.of(post) : List.of();
        }

        // Try to retrieve from cache
        String cacheKey = getCacheKey();
        if (context.hasCache(cacheKey)) {
            return context.getFromCache(cacheKey);
        }

        // Filter all posts
        List<Post> allPosts = context.getPostRepository().findAll();
        List<Post> result = allPosts.stream()
                .filter(this::matchesPost)
                .toList();

        context.addToCache(cacheKey, result);
        return result;
    }

    protected abstract String getCacheKey();

    protected abstract boolean matchesPost(Post post);
}
