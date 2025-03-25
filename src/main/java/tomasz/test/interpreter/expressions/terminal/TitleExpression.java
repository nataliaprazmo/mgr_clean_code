package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;

// L4 interpreter terminal expression
public class TitleExpression extends BaseExpression {
    public TitleExpression(String keyword) {
        super(keyword);
    }

    @Override
    protected String getCacheKey() {
        return "title:" + searchValue;
    }

    @Override
    protected boolean matchesPost(Post post) {
        return post.getTitle().toLowerCase().contains(searchValue.toLowerCase());
    }
}
