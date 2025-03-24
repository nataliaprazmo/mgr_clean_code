package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;

// L4 interpreter terminal expression
public class TagExpression extends BaseExpression {
    public TagExpression(String tagName) {
        super(tagName);
    }

    @Override
    protected String getCacheKey() {
        return "tag:" + searchValue;
    }

    @Override
    protected boolean matchesPost(Post post) {
        return post.getTags().stream()
                .anyMatch(tag -> tag.getName().toLowerCase().contains(searchValue.toLowerCase()));
    }
}
