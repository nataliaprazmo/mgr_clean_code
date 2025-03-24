package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.services.RecommendationService;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// usage L4 interpreter
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {
    private final PostRepository postRepository;
    private final QueryParser queryParser;

    public List<Post> getRecommendedPosts(User user, int limit) {
        String query = "category:All";

        if (user != null && user.getRecommendationQuery() != null && !user.getRecommendationQuery().isEmpty()) {
            query = user.getRecommendationQuery();
        }

        try {
            Expression recommendationExpression = queryParser.parse(query);
            Context context = new Context(postRepository);
            List<Post> recommendedPosts = recommendationExpression.interpret(context);

            return recommendedPosts.stream()
                    .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return postRepository.findAll().stream()
                    .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());
        }
    }
}
