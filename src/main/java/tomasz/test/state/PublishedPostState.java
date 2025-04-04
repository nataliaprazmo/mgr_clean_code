package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

public class PublishedPostState implements PostState {
    @Override
    public Post publish(Post post, User user) {
        // Already published
        return post;
    }

    @Override
    public Post archive(Post post, User user) {
        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
            return post;
        }
        throw PostException.unauthorized();
    }

    @Override
    public Post draft(Post post, User user) {
        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
            // Revert to draft by adding "(Draft)" prefix
            post.setTitle("(Draft) " + post.getTitle());
            return post;
        }
        throw PostException.unauthorized();
    }

    @Override
    public String getStateName() {
        return PostStatus.PUBLISHED.toString();
    }

    @Override
    public Class<? extends PostState> getStateClass() {
        return PublishedPostState.class;
    }
}
