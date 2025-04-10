package tomasz.test.interpreter.expressions.terminal;

import tomasz.test.models.post.Post;

// L4 interpreter terminal expression
public class ContentExpression extends BaseExpression {
    public ContentExpression(String keyword) {
        super(keyword);
    }

    @Override
    protected String getCacheKey() {
        return "content:" + searchValue;
    }

//    protected boolean matchesPost(Post post) {
//        return post.getContent().toLowerCase().contains(searchValue.toLowerCase());
//    }

    @Override
    protected boolean matchesPost(Post post) {
        return contentContainsKeyword(post);
    }

    // T9 jedna rola funkcji
    private boolean contentContainsKeyword(Post post) {
        return post.getContent().toLowerCase().contains(searchValue.toLowerCase());
    }
}
