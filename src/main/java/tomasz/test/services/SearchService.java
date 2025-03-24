package tomasz.test.services;

import tomasz.test.models.post.Post;

import java.util.List;

// usage L4 interpreter
public interface SearchService {
     List<Post> search(String query);
}
