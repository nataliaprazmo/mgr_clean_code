package tomasz.test.models.user;

import java.util.Iterator;
import java.util.List;

// L4 start iterator
public class UserIterator implements Iterator<User> {
    private final Iterator<User> internalIterator;

    public UserIterator(List<User> users) {
        this.internalIterator = users.iterator();
    }

    @Override
    public boolean hasNext() {
        return internalIterator.hasNext();
    }

    @Override
    public User next() {
        return internalIterator.next();
    }
}