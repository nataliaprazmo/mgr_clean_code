package tomasz.test.utils;

import java.util.Iterator;

public interface IterableCollection<T> {
    Iterator<T> createIterator();
}
