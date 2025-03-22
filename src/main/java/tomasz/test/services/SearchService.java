package tomasz.test.services;

import tomasz.test.models.Post;
import tomasz.test.repositories.PostRepository;

import java.util.List;

// usage L4 interpreter
public interface SearchService {
     List<Post> search(String query);
}
