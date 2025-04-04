package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

public class DraftPostState implements PostState {
    @Override
    public Post publish(Post post, User user) {
        // Validate if user has permission to publish
        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
            // Remove "(Draft)" prefix
            post.setTitle(post.getTitle().replace("(Draft) ", ""));
            return post;
        }
        throw PostException.unauthorized();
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
        // Already in draft state
        return post;
    }

    @Override
    public String getStateName() {
        return PostStatus.DRAFT.toString();
    }

    @Override
    public Class<? extends PostState> getStateClass() {
        return DraftPostState.class;
    }
}
