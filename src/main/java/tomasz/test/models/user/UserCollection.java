package tomasz.test.models.user;

import tomasz.test.utils.IterableCollection;

import java.util.Iterator;
import java.util.List;

// L4 start iterator
public class UserCollection implements IterableCollection<User> {
    private final List<User> users;

    public UserCollection(List<User> users) {
        this.users = users;
    }

    @Override
    public Iterator<User> createIterator() {
        return new UserIterator(users);
    }
}
