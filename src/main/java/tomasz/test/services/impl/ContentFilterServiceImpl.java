package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.post.PostRepository;
import tomasz.test.services.ContentFilterService;

import java.util.List;
import java.util.stream.Collectors;

//t8 zasady1 - Base content filter service with LSP support
// usage L4 interpreter
@Primary
@Service
@RequiredArgsConstructor
public class ContentFilterServiceImpl implements ContentFilterService {
    protected final PostRepository postRepository;
    protected final QueryParser queryParser;

    public List<Post> getFilteredPosts(User user, List<Post> posts) {
        if (user == null || user.getContentFilterQuery() == null || user.getContentFilterQuery().isEmpty()) {
            return posts;
        }

        try {
            // usage t8 zasady
            Expression filterExpression = createFilterExpression(user);
            // end t8 zasady

            Context context = new Context(postRepository);

            return posts.stream()
                    .filter(post -> {
                        context.setCurrentPost(post);
                        List<Post> result = filterExpression.interpret(context);
                        // usage t8 zasady
                        return shouldIncludePost(result, post);
                        // end t8 zasady
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return posts;
        }
    }

    // usage t8 zasady
    // Protected methods that can be overridden by subclasses
    protected Expression createFilterExpression(User user) {
        return queryParser.parse(user.getContentFilterQuery());
    }

    protected boolean shouldIncludePost(List<Post> result, Post post) {
        // Default implementation: include if result is not empty
        return !result.isEmpty();
    }
    // end t8 zasady
}
