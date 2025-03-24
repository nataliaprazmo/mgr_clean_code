package tomasz.test.interpreter.expressions.nonterminal;

import lombok.RequiredArgsConstructor;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;

import java.util.List;

// L4 interpreter non-terminal expression
@RequiredArgsConstructor
public class AndExpression implements Expression {
    private final Expression left;
    private final Expression right;

    @Override
    public List<Post> interpret(Context context) {
        if (context.getCurrentPost() != null) {
            List<Post> leftResult = left.interpret(context);
            if (leftResult.isEmpty()) {
                return List.of();
            }
            return right.interpret(context);
        }

        List<Post> leftResult = left.interpret(context);
        List<Post> rightResult = right.interpret(context);

        return leftResult.stream()
                .filter(rightResult::contains)
                .toList();
    }
}
