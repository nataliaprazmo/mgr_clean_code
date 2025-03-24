package tomasz.test.models.post;

import tomasz.test.repositories.postRepository.PostRepository;
import tomasz.test.utils.IterableCollection;

import java.util.Iterator;
import java.util.List;

// L4 start iterator
public class PostCollection implements IterableCollection<Post> {
    private final List<Post> posts;

    public PostCollection(List<Post> posts) {
        this.posts = posts;
    }

    @Override
    public Iterator<Post> createIterator() {
        return new PostIterator(posts);
    }
}
