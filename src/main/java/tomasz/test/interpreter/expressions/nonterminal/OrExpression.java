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

//    public List<Post> interpret(Context context) {
//        if (context.getCurrentPost() != null) {
//            List<Post> leftResult = left.interpret(context);
//            if (!leftResult.isEmpty()) {
//                return leftResult;
//            }
//            return right.interpret(context);
//        }
//
//        List<Post> leftResult = left.interpret(context);
//        List<Post> rightResult = right.interpret(context);
//
//        Set<Post> result = new HashSet<>(leftResult);
//        result.addAll(rightResult);
//
//        return new ArrayList<>(result);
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

        if (!leftResult.isEmpty()) {
            return leftResult;
        }

        return right.interpret(context);
    }

    // T9 jedna rola funkcji
    private List<Post> interpretForAllPosts(Context context) {
        List<Post> leftResult = left.interpret(context);
        List<Post> rightResult = right.interpret(context);

        return mergePosts(leftResult, rightResult);
    }

    // T9 jedna rola funkcji
    private List<Post> mergePosts(List<Post> leftPosts, List<Post> rightPosts) {
        Set<Post> result = new HashSet<>(leftPosts);
        result.addAll(rightPosts);
        return new ArrayList<>(result);
    }
}
