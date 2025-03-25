package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;

// L4 interpreter terminal expression
public class AuthorExpression extends BaseExpression {
    public AuthorExpression(String authorName) {
        super(authorName);
    }

    @Override
    protected String getCacheKey() {
        return "author:" + searchValue;
    }

    @Override
    protected boolean matchesPost(Post post) {
        return post.getAuthor() != null &&
                post.getAuthor().getUsername().toLowerCase().contains(searchValue.toLowerCase());
    }
}
