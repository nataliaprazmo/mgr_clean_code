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

//    protected boolean matchesPost(Post post) {
//        return post.getAuthor() != null &&
//                post.getAuthor().getUsername().toLowerCase().contains(searchValue.toLowerCase());
//    }

    @Override
    protected boolean matchesPost(Post post) {
        return hasAuthor(post) && authorNameMatches(post);
    }

    // T9 jedna rola funkcji
    private boolean hasAuthor(Post post) {
        return post.getAuthor() != null;
    }

    // T9 jedna rola funkcji
    private boolean authorNameMatches(Post post) {
        return post.getAuthor().getUsername().toLowerCase().contains(searchValue.toLowerCase());
    }
}
