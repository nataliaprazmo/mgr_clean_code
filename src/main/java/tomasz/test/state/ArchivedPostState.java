package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

public class ArchivedPostState implements PostState {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String DRAFT_PREFIX = "(Draft) ";
    private static final String ADMIN_ROLE = "ROLE_ADMIN";

//    public Post publish(Post post, User user) {
//        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
//            // Remove "(Draft)" prefix if it exists
//            post.setTitle(post.getTitle().replace("(Draft) ", ""));
//            return post;
//        }
//        throw PostException.unauthorized();
//    }

    @Override
    public Post publish(Post post, User user) {
        validateAuthorization(post, user);
        return removeDraftPrefix(post);
    }

    @Override
    public Post archive(Post post, User user) {
        // Już zarchiwizowany
        return post;
    }

//    public Post draft(Post post, User user) {
//        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
//            // Ensure "(Draft)" prefix
//            if (!post.getTitle().startsWith("(Draft) ")) {
//                post.setTitle("(Draft) " + post.getTitle());
//            }
//            return post;
//        }
//        throw PostException.unauthorized();
//    }

    @Override
    public Post draft(Post post, User user) {
        validateAuthorization(post, user);
        return addDraftPrefix(post);
    }

    // T9 jedna rola funkcji
    private Post removeDraftPrefix(Post post) {
        // Usuń prefix "(Draft) " jeśli istnieje
        String title = post.getTitle().replace(DRAFT_PREFIX, "");
        post.setTitle(title);
        return post;
    }

    // T9 jedna rola funkcji
    private Post addDraftPrefix(Post post) {
        // Upewnij się, że tytuł zaczyna się od "(Draft) "
        if (!hasDraftPrefix(post)) {
            String newTitle = DRAFT_PREFIX + post.getTitle();
            post.setTitle(newTitle);
        }
        return post;
    }

    // T9 jedna rola funkcji
    private boolean hasDraftPrefix(Post post) {
        return post.getTitle().startsWith(DRAFT_PREFIX);
    }

    // T9 jedna rola funkcji
    private void validateAuthorization(Post post, User user) {
        if (!isAuthorized(post, user)) {
            throw PostException.unauthorized();
        }
    }

    private boolean isAuthorized(Post post, User user) {
        return isAuthor(post, user) || isAdmin(user);
    }

    private boolean isAuthor(Post post, User user) {
        return post.getAuthor().equals(user);
    }

    private boolean isAdmin(User user) {
        // Było: user.getRoles().contains("ROLE_ADMIN")
        return user.getRoles().contains(ADMIN_ROLE);
    }
}