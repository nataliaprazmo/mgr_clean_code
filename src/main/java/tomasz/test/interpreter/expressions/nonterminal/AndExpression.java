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

//    public List<Post> interpret(Context context) {
//        if (context.getCurrentPost() != null) {
//            List<Post> leftResult = left.interpret(context);
//            if (leftResult.isEmpty()) {
//                return List.of();
//            }
//            return right.interpret(context);
//        }
//
//        List<Post> leftResult = left.interpret(context);
//        List<Post> rightResult = right.interpret(context);
//
//        return leftResult.stream()
//                .filter(rightResult::contains)
//                .toList();
//    }

    // wydzielenie różnych funkcjonalności do funkcji
    @Override
    public List<Post> interpret(Context context) {
        if (isEvaluatingSinglePost(context)) {
            return interpretForSinglePost(context);
        }
        return interpretForAllPosts(context);
    }

    // T9 jedna rola funkcji
    private boolean isEvaluatingSinglePost(Context context) {
        return context.getCurrentPost() != null;
    }

    // T9 jedna rola funkcji
    private List<Post> interpretForSinglePost(Context context) {
        List<Post> leftResult = left.interpret(context);

        if (leftResult.isEmpty()) {
            return List.of();
        }

        return right.interpret(context);
    }

    // T9 jedna rola funkcji
    private List<Post> interpretForAllPosts(Context context) {
        List<Post> leftResult = left.interpret(context);
        List<Post> rightResult = right.interpret(context);

        return filterMatchingPosts(leftResult, rightResult);
    }

    // T9 jedna rola funkcji
    private List<Post> filterMatchingPosts(List<Post> leftPosts, List<Post> rightPosts) {
        return leftPosts.stream()
                .filter(rightPosts::contains)
                .toList();
    }
}
