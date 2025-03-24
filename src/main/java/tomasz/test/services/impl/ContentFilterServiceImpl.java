package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.services.ContentFilterService;

import java.util.List;
import java.util.stream.Collectors;

// usage L4 interpreter
@Service
@RequiredArgsConstructor
public class ContentFilterServiceImpl implements ContentFilterService {
    private final PostRepository postRepository;
    private final QueryParser queryParser;

    public List<Post> getFilteredPosts(User user, List<Post> posts) {
        if (user == null || user.getContentFilterQuery() == null || user.getContentFilterQuery().isEmpty()) {
            return posts;
        }

        try {
            Expression filterExpression = queryParser.parse(user.getContentFilterQuery());
            Context context = new Context(postRepository);

            return posts.stream()
                    .filter(post -> {
                        context.setCurrentPost(post);
                        List<Post> result = filterExpression.interpret(context);
                        return !result.isEmpty();
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return posts;
        }
    }
}
