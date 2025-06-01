package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;
import tomasz.test.models.tag.Tag;

// L4 interpreter terminal expression
public class TagExpression extends BaseExpression {
    public TagExpression(String tagName) {
        super(tagName);
    }

    @Override
    protected String getCacheKey() {
        return "tag:" + searchValue;
    }

//    protected boolean matchesPost(Post post) {
//        return post.getTags().stream()
//                .anyMatch(tag -> tag.getName().toLowerCase().contains(searchValue.toLowerCase()));
//    }

    @Override
    protected boolean matchesPost(Post post) {
        return postHasMatchingTag(post);
    }

    // T9 jedna rola funkcji
    private boolean postHasMatchingTag(Post post) {
        return post.getTags().stream()
                .anyMatch(this::tagNameMatches);
    }

    // T9 jedna rola funkcji
    private boolean tagNameMatches(Tag tag) {
        return tag.getName().toLowerCase().contains(searchValue.toLowerCase());
    }
}
