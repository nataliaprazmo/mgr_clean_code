package tomasz.test.models.logEntry;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

// L4 iterator start
public class LogEntryIterator implements Iterator<LogEntry> {
    private final Iterator<LogEntry> internalIterator;

    public LogEntryIterator(Set<LogEntry> logs) {
        this.internalIterator = logs.iterator();
    }

    @Override
    public boolean hasNext() {
        return internalIterator.hasNext();
    }

    @Override
    public LogEntry next() {
        return internalIterator.next();
    }
}
