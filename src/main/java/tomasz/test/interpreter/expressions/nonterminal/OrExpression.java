package tomasz.test.interpreter.expressions.nonterminal;

import lombok.RequiredArgsConstructor;
import tomasz.test.interpreter.Context;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.models.post.Post;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// L4 interpreter non-terminal expression
@RequiredArgsConstructor
public class OrExpression implements Expression {
    private final Expression left;
    private final Expression right;

    @Override
    public List<Post> interpret(Context context) {
        if (context.getCurrentPost() != null) {
            List<Post> leftResult = left.interpret(context);
            if (!leftResult.isEmpty()) {
                return leftResult;
            }
            return right.interpret(context);
        }

        List<Post> leftResult = left.interpret(context);
        List<Post> rightResult = right.interpret(context);

        Set<Post> result = new HashSet<>(leftResult);
        result.addAll(rightResult);

        return new ArrayList<>(result);
    }
}
