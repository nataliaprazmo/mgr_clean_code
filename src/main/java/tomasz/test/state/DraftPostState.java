package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

public class DraftPostState implements PostState {
    // Stałe dla eliminacji magicznych ciągów znaków
    private static final String DRAFT_PREFIX = "(Draft) ";
    private static final String ADMIN_ROLE = "ROLE_ADMIN";

//    public Post publish(Post post, User user) {
//        // Validate if user has permission to publish
//        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
//            // Remove "(Draft)" prefix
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

    @Override
    public Post draft(Post post, User user) {
        // Już w stanie szkicu
        return post;
    }

    private Post removeDraftPrefix(Post post) {
        // Usuń prefix "(Draft) "
        String title = post.getTitle().replace(DRAFT_PREFIX, "");
        post.setTitle(title);
        return post;
    }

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
        return user.getRoles().contains(ADMIN_ROLE);
    }
}
