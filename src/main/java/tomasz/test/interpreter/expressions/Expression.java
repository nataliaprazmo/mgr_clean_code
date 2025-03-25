package tomasz.test.interpreter.expressions;

import tomasz.test.interpreter.Context;
import tomasz.test.models.post.Post;

import java.util.List;

// start L4 interpreter expression
public interface Expression {
    List<Post> interpret(Context context);
}
