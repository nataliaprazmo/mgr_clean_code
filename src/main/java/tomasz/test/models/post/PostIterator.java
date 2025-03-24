package tomasz.test.models.post;

import java.util.Iterator;
import java.util.List;

// L4 start iterator
public class PostIterator implements Iterator<Post> {
    private final Iterator<Post> internalIterator;

    public PostIterator(List<Post> posts) {
        this.internalIterator = posts.iterator();
    }

    @Override
    public boolean hasNext() {
        return internalIterator.hasNext();
    }

    @Override
    public Post next() {
        return internalIterator.next();
    }
}
