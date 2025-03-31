package tomasz.test.state;

import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

public interface PostState {
    Post publish(Post post, User user);

    Post archive(Post post, User user);

    Post draft(Post post, User user);

    String getStateName();

    Class<? extends PostState> getStateClass();
}