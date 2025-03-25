package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;

// L4 interpreter terminal expression
public class CategoryExpression extends BaseExpression {
    public CategoryExpression(String categoryName) {
        super(categoryName);
    }

    @Override
    protected String getCacheKey() {
        return "category:" + searchValue;
    }

    @Override
    protected boolean matchesPost(Post post) {
        return post.getCategory() != null &&
                post.getCategory().getName().toLowerCase().contains(searchValue.toLowerCase());
    }
}
