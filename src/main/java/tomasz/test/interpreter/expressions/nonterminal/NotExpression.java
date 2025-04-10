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

//    public List<Post> interpret(Context context) {
//        if (context.getCurrentPost() != null) {
//            List<Post> result = expression.interpret(context);
//            return result.isEmpty() ? List.of(context.getCurrentPost()) : List.of();
//        }
//
//        List<Post> excludePosts = expression.interpret(context);
//        List<Post> allPosts = context.getPostRepository().findAll();
//
//        return allPosts.stream()
//                .filter(post -> !excludePosts.contains(post))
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
        List<Post> result = expression.interpret(context);

        if (result.isEmpty()) {
            return List.of(context.getCurrentPost());
        }

        return List.of();
    }

    // T9 jedna rola funkcji
    private List<Post> interpretForAllPosts(Context context) {
        List<Post> excludePosts = expression.interpret(context);
        List<Post> allPosts = context.getPostRepository().findAll();

        return excludeMatchingPosts(allPosts, excludePosts);
    }

    // T9 jedna rola funkcji
    private List<Post> excludeMatchingPosts(List<Post> allPosts, List<Post> excludePosts) {
        return allPosts.stream()
                .filter(post -> !excludePosts.contains(post))
                .toList();
    }
}
