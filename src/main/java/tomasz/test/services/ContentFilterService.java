package tomasz.test.services;

import tomasz.test.models.Post;
import tomasz.test.models.User;

import java.util.List;

// usage L4 interpreter
public interface ContentFilterService {
    List<Post> getFilteredPosts(User user, List<Post> posts);
}
