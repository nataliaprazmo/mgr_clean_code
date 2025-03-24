package tomasz.test.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.services.SearchService;

import java.util.Collections;
import java.util.List;

// usage L4 interpreter
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    private final PostRepository postRepository;

    @Override
    public List<Post> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return postRepository.findAll();
        }

        try {
            QueryParser parser = new QueryParser();
            Expression expression = parser.parse(query);
            Context context = new Context(postRepository);
            return expression.interpret(context);
        } catch (IllegalArgumentException e) {
            System.err.println("Search query parsing error: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
