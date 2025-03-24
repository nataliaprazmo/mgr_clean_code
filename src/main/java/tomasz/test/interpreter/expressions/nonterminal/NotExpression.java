package tomasz.test.interpreter.expressions.nonterminal;

import lombok.RequiredArgsConstructor;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;

import java.util.List;

// L4 interpreter non-terminal expression
@RequiredArgsConstructor
public class NotExpression implements Expression {
    private final Expression expression;

    @Override
    public List<Post> interpret(Context context) {
        if (context.getCurrentPost() != null) {
            List<Post> result = expression.interpret(context);
            return result.isEmpty() ? List.of(context.getCurrentPost()) : List.of();
        }

        List<Post> excludePosts = expression.interpret(context);
        List<Post> allPosts = context.getPostRepository().findAll();

        return allPosts.stream()
                .filter(post -> !excludePosts.contains(post))
                .toList();
    }
}
