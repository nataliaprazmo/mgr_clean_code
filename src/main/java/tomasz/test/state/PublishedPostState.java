package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

public class PublishedPostState implements PostState {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String DRAFT_PREFIX = "(Draft) ";
    private static final String ADMIN_ROLE = "ROLE_ADMIN";

    @Override
    public Post publish(Post post, User user) {
        // Już opublikowany
        return post;
    }

//    public Post archive(Post post, User user) {
//        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
//            return post;
//        }
//        throw PostException.unauthorized();
//    }

    @Override
    public Post archive(Post post, User user) {
        validateAuthorization(post, user);
        return post;
    }

//    public Post draft(Post post, User user) {
//        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
//            // Revert to draft by adding "(Draft)" prefix
//            post.setTitle("(Draft) " + post.getTitle());
//            return post;
//        }
//        throw PostException.unauthorized();
//    }

    @Override
    public Post draft(Post post, User user) {
        validateAuthorization(post, user);
        return addDraftPrefix(post);
    }

    private Post addDraftPrefix(Post post) {
        // Przywróć do szkicu dodając prefix "(Draft) "
        String newTitle = DRAFT_PREFIX + post.getTitle();
        post.setTitle(newTitle);
        return post;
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
