package tomasz.test.services;

import tomasz.test.models.Post;
import tomasz.test.models.User;

import java.util.List;

// usage L4 interpreter
public interface RecommendationService {
    List<Post> getRecommendedPosts(User user, int limit);
}
