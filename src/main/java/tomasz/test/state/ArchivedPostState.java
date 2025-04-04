package tomasz.test.state;

import tomasz.test.exceptions.PostException;
import tomasz.test.models.post.Post;
import tomasz.test.models.enums.PostStatus;
import tomasz.test.models.user.User;

public class ArchivedPostState implements PostState {
    @Override
    public Post publish(Post post, User user) {
        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
            // Remove "(Draft)" prefix if it exists
            post.setTitle(post.getTitle().replace("(Draft) ", ""));
            return post;
        }
        throw PostException.unauthorized();
    }

    @Override
    public Post archive(Post post, User user) {
        // Already archived
        return post;
    }

    @Override
    public Post draft(Post post, User user) {
        if (post.getAuthor().equals(user) || user.getRoles().contains("ROLE_ADMIN")) {
            // Ensure "(Draft)" prefix
            if (!post.getTitle().startsWith("(Draft) ")) {
                post.setTitle("(Draft) " + post.getTitle());
            }
            return post;
        }
        throw PostException.unauthorized();
    }

    @Override
    public String getStateName() {
        return PostStatus.ARCHIVED.toString();
    }

    @Override
    public Class<? extends PostState> getStateClass() {
        return ArchivedPostState.class;
    }
}