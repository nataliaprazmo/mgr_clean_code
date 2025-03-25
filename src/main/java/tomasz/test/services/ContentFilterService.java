package tomasz.test.services;

import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;

import java.util.List;

// usage L4 interpreter
public interface ContentFilterService {
    List<Post> getFilteredPosts(User user, List<Post> posts);
}
